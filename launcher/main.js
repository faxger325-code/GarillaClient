const { app, BrowserWindow, ipcMain, shell } = require("electron");
const fs = require("node:fs");
const path = require("node:path");
const os = require("node:os");
const https = require("node:https");
const { spawn } = require("node:child_process");
const { Client } = require("minecraft-launcher-core");
const { Auth } = require("msmc");

const OWNER = "faxger325-code";
const REPO = "GarillaClient";
const RELEASE_API = `https://api.github.com/repos/${OWNER}/${REPO}/releases/latest`;
const MC_VERSION = "1.21.11";
const FABRIC_LOADER = "0.18.1";
const MOD_FILE = "GorillaClient-Minecraft-1.21.11.jar";
let account = null;
let gameProcess = null;
let mainWindow = null;

function request(url, headers = {}) {
  return new Promise((resolve, reject) => {
    https.get(url, { headers: { "User-Agent": "GorillaClientLauncher", ...headers } }, response => {
      if (response.statusCode >= 300 && response.statusCode < 400 && response.headers.location) {
        response.resume(); resolve(request(response.headers.location, headers)); return;
      }
      if (response.statusCode !== 200) { const status=response.statusCode; response.resume(); reject(new Error(`HTTP ${status} при загрузке ${url}`)); return; }
      const chunks=[]; response.on("data", chunk=>chunks.push(chunk)); response.on("end",()=>resolve(Buffer.concat(chunks)));
    }).on("error", reject);
  });
}
function gameDir() { return path.join(app.getPath("appData"), ".gorilla", "minecraft"); }
function modsDir() { return path.join(gameDir(), "mods"); }
function modPath() { return path.join(modsDir(), MOD_FILE); }
function status() { return { installed: fs.existsSync(modPath()) && fs.statSync(modPath()).size>0, signedIn: !!account, player: account?.profile?.name || null, gameDir: gameDir(), modsDir: modsDir(), running: !!gameProcess }; }

async function latestJar() {
  const raw=await request(RELEASE_API,{Accept:"application/vnd.github+json"});
  const release=JSON.parse(raw.toString("utf8"));
  const asset=(release.assets||[]).find(x=>x.name.toLowerCase().endsWith(".jar") && x.name.toLowerCase().includes("gorilla"));
  if(!asset) throw new Error("В GitHub Releases нет JAR Gorilla Client. Сначала опубликуй собранный мод.");
  return {url:asset.browser_download_url,name:asset.name,tag:release.tag_name};
}
async function installMod() {
  const release=await latestJar(); const data=await request(release.url,{Accept:"application/octet-stream"});
  if(data.length<1024) throw new Error("Загруженный файл слишком маленький и не похож на JAR.");
  fs.mkdirSync(modsDir(),{recursive:true}); const dest=modPath(); const temp=dest+".download";
  fs.writeFileSync(temp,data); fs.renameSync(temp,dest);
  return {installed:true,destination:dest,release:release.tag,bytes:data.length};
}
async function signIn() {
  const auth=new Auth("select_account");
  const xbox=await auth.launch("electron");
  account=await xbox.getMinecraft();
  const owned=await account.entitlements();
  if(!owned.some(x=>x==="game_minecraft"||x==="product_minecraft")) { account=null; throw new Error("У этого Microsoft-аккаунта не найдена лицензия Minecraft Java."); }
  return {signedIn:true,player:account.profile.name};
}
async function installFabric() {
  const root=gameDir(); fs.mkdirSync(root,{recursive:true});
  const installerVersion="1.0.1";
  const installerUrl=`https://maven.fabricmc.net/net/fabricmc/fabric-installer/${installerVersion}/fabric-installer-${installerVersion}.jar`;
  const jar=path.join(app.getPath("temp"),"fabric-installer.jar");
  fs.writeFileSync(jar,await request(installerUrl));
  const java=process.env.JAVA_HOME ? path.join(process.env.JAVA_HOME,"bin","java.exe") : "java";
  await new Promise((resolve,reject)=>{
    const child=spawn(java,["-jar",jar,"client","-dir",root,"-mcversion",MC_VERSION,"-loader",FABRIC_LOADER,"-noprofile"],{windowsHide:true});
    let stderr=""; child.stderr.on("data",d=>stderr+=d.toString()); child.on("error",reject);
    child.on("close",code=>code===0?resolve():reject(new Error("Fabric installer завершился с ошибкой: "+stderr.slice(-1200))));
  });
  return {installed:true,root};
}
async function launchGame() {
  if(!account) throw new Error("Сначала войди через Microsoft.");
  if(!fs.existsSync(modPath())) throw new Error("Сначала скачай Gorilla Client на вкладке Home.");
  await installFabric();
  const launcher=new Client();
  launcher.on("debug",line=>mainWindow?.webContents.send("gorilla:log",String(line)));
  launcher.on("data",line=>mainWindow?.webContents.send("gorilla:log",String(line)));
  launcher.on("close",code=>{gameProcess=null;mainWindow?.webContents.send("gorilla:game-closed",code);});
  gameProcess=await launcher.launch({
    authorization:account.mclc(), root:gameDir(),
    version:{number:`fabric-loader-${FABRIC_LOADER}-${MC_VERSION}`,type:"release"},
    memory:{max:"4G",min:"2G"}
  });
  return {started:true};
}
function createWindow() {
  mainWindow=new BrowserWindow({width:980,height:680,minWidth:760,minHeight:560,backgroundColor:"#09070e",title:"Gorilla Client",autoHideMenuBar:true,
    webPreferences:{preload:path.join(__dirname,"preload.js"),contextIsolation:true,nodeIntegration:false,sandbox:true}});
  mainWindow.loadFile("index.html");
}
app.whenReady().then(()=>{
  ipcMain.handle("gorilla:install",installMod);
  ipcMain.handle("gorilla:signin",signIn);
  ipcMain.handle("gorilla:launch",launchGame);
  ipcMain.handle("gorilla:open-mods",()=>{fs.mkdirSync(modsDir(),{recursive:true});return shell.openPath(modsDir());});
  ipcMain.handle("gorilla:open-game-folder",()=>{fs.mkdirSync(gameDir(),{recursive:true});return shell.openPath(gameDir());});
  ipcMain.handle("gorilla:status",status);
  createWindow();
  app.on("activate",()=>{if(BrowserWindow.getAllWindows().length===0)createWindow();});
});
app.on("window-all-closed",()=>{if(process.platform!=="darwin")app.quit();});
