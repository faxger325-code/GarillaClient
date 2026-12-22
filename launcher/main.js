const { app, BrowserWindow, ipcMain, shell } = require("electron");
const fs = require("node:fs");
const path = require("node:path");
const https = require("node:https");
const { spawn } = require("node:child_process");
const { Client } = require("minecraft-launcher-core");
const { Auth } = require("msmc");

const OWNER = "faxger325-code";
const REPO = "GarillaClient";
const RELEASE_API = `https://api.github.com/repos/${OWNER}/${REPO}/releases/latest`;
const MC_VERSION = "1.21.11";
const FABRIC_LOADER = "0.18.1";
const FABRIC_PROFILE = `fabric-loader-${FABRIC_LOADER}-${MC_VERSION}`;
const MOD_FILE = "GorillaClient-Minecraft-1.21.11.jar";

let account = null;
let gameProcess = null;
let mainWindow = null;
let busy = false;

function log(message) {
  mainWindow?.webContents.send("gorilla:log", String(message));
}

function request(url, headers = {}) {
  return new Promise((resolve, reject) => {
    https.get(url, { headers: { "User-Agent": "GorillaClientLauncher", ...headers } }, response => {
      if (response.statusCode >= 300 && response.statusCode < 400 && response.headers.location) {
        response.resume();
        request(response.headers.location, headers).then(resolve, reject);
        return;
      }
      if (response.statusCode !== 200) {
        const status = response.statusCode;
        response.resume();
        reject(new Error(`HTTP ${status} при загрузке ${url}`));
        return;
      }
      const chunks = [];
      response.on("data", chunk => chunks.push(chunk));
      response.on("end", () => resolve(Buffer.concat(chunks)));
      response.on("error", reject);
    }).on("error", reject);
  });
}

function gameDir() {
  return path.join(app.getPath("appData"), ".gorilla", "minecraft");
}

function ensureGameDirectories() {
  const root = gameDir();
  const directories = [
    root,
    "versions",
    "libraries",
    "assets",
    path.join("assets", "indexes"),
    path.join("assets", "objects"),
    "mods",
    "config",
    "resourcepacks",
    "shaderpacks",
    "saves",
    "screenshots",
    "logs",
    "crash-reports"
  ];
  for (const relative of directories) {
    fs.mkdirSync(relative === root ? root : path.join(root, relative), { recursive: true });
  }
  return root;
}

function modsDir() {
  return path.join(gameDir(), "mods");
}
function modPath() {
  return path.join(modsDir(), MOD_FILE);
}
function fabricProfilePath() {
  return path.join(gameDir(), "versions", FABRIC_PROFILE, FABRIC_PROFILE + ".json");
}
function isNonEmptyFile(file) {
  try { return fs.statSync(file).isFile() && fs.statSync(file).size > 0; }
  catch { return false; }
}
function status() {
  return {
    installed: isNonEmptyFile(modPath()) && isNonEmptyFile(fabricProfilePath()),
    modInstalled: isNonEmptyFile(modPath()),
    fabricInstalled: isNonEmptyFile(fabricProfilePath()),
    signedIn: !!account,
    player: account?.profile?.name || null,
    gameDir: gameDir(),
    modsDir: modsDir(),
    running: !!gameProcess
  };
}

async function latestJar() {
  const raw = await request(RELEASE_API, { Accept: "application/vnd.github+json" });
  const release = JSON.parse(raw.toString("utf8"));
  const asset = (release.assets || []).find(x =>
    x.name === MOD_FILE || (x.name.toLowerCase().endsWith(".jar") && x.name.toLowerCase().includes("gorilla"))
  );
  if (!asset) {
    throw new Error("В GitHub Releases нет JAR Gorilla Client для Minecraft 1.21.11.");
  }
  return { url: asset.browser_download_url, name: asset.name, tag: release.tag_name };
}

async function installMod() {
  log("Проверяю последнюю сборку Gorilla Client…");
  const release = await latestJar();
  const data = await request(release.url, { Accept: "application/octet-stream" });
  if (data.length < 1024 || data[0] !== 0x50 || data[1] !== 0x4b) {
    throw new Error("Загруженный файл не прошёл проверку JAR/ZIP.");
  }
  fs.mkdirSync(modsDir(), { recursive: true });
  const dest = modPath();
  const temp = dest + ".download";
  try {
    fs.writeFileSync(temp, data);
    fs.renameSync(temp, dest);
  } finally {
    try { if (fs.existsSync(temp)) fs.unlinkSync(temp); } catch {}
  }
  log("Мод загружен: " + release.tag);
  return { installed: true, destination: dest, release: release.tag, bytes: data.length };
}

async function signIn() {
  const auth = new Auth("select_account");
  const xbox = await auth.launch("electron");
  const session = await xbox.getMinecraft();
  const owned = await session.entitlements();
  if (!owned.some(x => x === "game_minecraft" || x === "product_minecraft")) {
    account = null;
    throw new Error("У этого Microsoft-аккаунта не найдена лицензия Minecraft Java.");
  }
  account = session;
  return { signedIn: true, player: account.profile.name };
}

function javaExecutable() {
  if (process.env.JAVA_HOME) {
    const candidate = path.join(process.env.JAVA_HOME, "bin", process.platform === "win32" ? "java.exe" : "java");
    if (fs.existsSync(candidate)) return candidate;
  }
  return "java";
}

async function verifyJava() {
  const java = javaExecutable();
  const output = await new Promise((resolve, reject) => {
    const child = spawn(java, ["-version"], { windowsHide: true });
    let text = "";
    child.stdout.on("data", d => text += d.toString());
    child.stderr.on("data", d => text += d.toString());
    child.on("error", () => reject(new Error("Java 21 не найдена. Установи Java 21 и повтори запуск.")));
    child.on("close", code => code === 0 ? resolve(text) : reject(new Error("Не удалось проверить Java. Нужна Java 21.")));
  });
  const match = output.match(/version "(\d+)(?:\.(\d+))?/);
  const major = match ? Number(match[1]) : 0;
  if (major < 21) throw new Error("Для Minecraft 1.21.11 нужна Java 21 или новее. Найдена версия: " + (match?.[0] || "неизвестно"));
  return java;
}

async function installFabric() {
  const root = ensureGameDirectories();
  if (isNonEmptyFile(fabricProfilePath())) {
    log("Fabric " + FABRIC_LOADER + " уже установлен.");
    return { installed: true, root, alreadyInstalled: true };
  }

  log("Устанавливаю Fabric " + FABRIC_LOADER + " для Minecraft " + MC_VERSION + "…");
  const installerVersion = "1.0.1";
  const installerUrl = `https://maven.fabricmc.net/net/fabricmc/fabric-installer/${installerVersion}/fabric-installer-${installerVersion}.jar`;
  const jar = path.join(app.getPath("temp"), "gorilla-fabric-installer-" + installerVersion + ".jar");
  const installerData = await request(installerUrl);
  if (installerData.length < 10000) throw new Error("Fabric Installer скачан некорректно.");
  fs.writeFileSync(jar, installerData);

  const java = await verifyJava();
  await new Promise((resolve, reject) => {
    const child = spawn(java, ["-jar", jar, "client", "-dir", root, "-mcversion", MC_VERSION, "-loader", FABRIC_LOADER], { windowsHide: true });
    let stderr = "";
    child.stdout.on("data", d => { const s = d.toString(); log(s.trim()); });
    child.stderr.on("data", d => { stderr += d.toString(); log(d.toString().trim()); });
    child.on("error", reject);
    child.on("close", code => code === 0 ? resolve() : reject(new Error("Fabric Installer завершился с ошибкой: " + stderr.slice(-1200))));
  });

  if (!isNonEmptyFile(fabricProfilePath())) {
    throw new Error("Fabric Installer завершился, но профиль " + FABRIC_PROFILE + " не найден.");
  }
  log("Fabric установлен.");
  return { installed: true, root };
}

async function installClient() {
  if (busy) throw new Error("Операция уже выполняется.");
  busy = true;
  try {
    const root = ensureGameDirectories();
    log("Создал папки Minecraft в " + root);
    await installMod();
    await installFabric();
    return { installed: true, gameDir: root };
  } finally {
    busy = false;
  }
}

async function launchGame() {
  if (gameProcess) throw new Error("Minecraft уже запущен.");
  if (!account) throw new Error("Сначала войди через Microsoft.");
  if (!isNonEmptyFile(modPath())) throw new Error("Сначала нажми DOWNLOAD и установи Gorilla Client.");
  if (!isNonEmptyFile(fabricProfilePath())) throw new Error("Fabric не установлен. Нажми DOWNLOAD для восстановления установки.");

  const java = await verifyJava();
  ensureGameDirectories();
  log("Подготавливаю Minecraft " + MC_VERSION + "…");
  const launcher = new Client();
  launcher.on("debug", line => log(line));
  launcher.on("data", line => log(line));
  launcher.on("close", code => {
    gameProcess = null;
    mainWindow?.webContents.send("gorilla:game-closed", code);
  });

  gameProcess = await launcher.launch({
    authorization: account.mclc(),
    root: gameDir(),
    javaPath: java,
    version: { number: FABRIC_PROFILE, type: "release" },
    memory: { max: "4G", min: "2G" }
  });
  return { started: true };
}

function createWindow() {
  mainWindow = new BrowserWindow({
    width: 980, height: 680, minWidth: 760, minHeight: 560,
    backgroundColor: "#09070e", title: "Gorilla Client", autoHideMenuBar: true,
    webPreferences: {
      preload: path.join(__dirname, "preload.js"),
      contextIsolation: true, nodeIntegration: false, sandbox: true
    }
  });
  mainWindow.loadFile("index.html");
}

app.whenReady().then(() => {
  ensureGameDirectories();
  ipcMain.handle("gorilla:install", installClient);
  ipcMain.handle("gorilla:signin", signIn);
  ipcMain.handle("gorilla:launch", launchGame);
  ipcMain.handle("gorilla:open-mods", () => {
    fs.mkdirSync(modsDir(), { recursive: true });
    return shell.openPath(modsDir());
  });
  ipcMain.handle("gorilla:open-game-folder", () => {
    ensureGameDirectories();
    return shell.openPath(gameDir());
  });
  ipcMain.handle("gorilla:status", status);
  createWindow();
  app.on("activate", () => {
    if (BrowserWindow.getAllWindows().length === 0) createWindow();
  });
});
app.on("window-all-closed", () => {
  if (process.platform !== "darwin") app.quit();
});
