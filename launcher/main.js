const { app, BrowserWindow, ipcMain, shell } = require("electron");
const fs = require("node:fs");
const path = require("node:path");
const os = require("node:os");
const https = require("node:https");

const OWNER = "faxger325-code";
const REPO = "GarillaClient";
const RELEASE_API = `https://api.github.com/repos/${OWNER}/${REPO}/releases/latest`;

function request(url, headers = {}) {
  return new Promise((resolve, reject) => {
    https.get(url, { headers: { "User-Agent": "GorillaClientLauncher", ...headers } }, response => {
      if (response.statusCode >= 300 && response.statusCode < 400 && response.headers.location) {
        response.resume();
        resolve(request(response.headers.location, headers));
        return;
      }
      if (response.statusCode !== 200) {
        response.resume();
        reject(new Error(`HTTP ${response.statusCode}`));
        return;
      }
      const chunks = [];
      response.on("data", chunk => chunks.push(chunk));
      response.on("end", () => resolve(Buffer.concat(chunks)));
    }).on("error", reject);
  });
}

function minecraftDir() {
  const appData = process.env.APPDATA || path.join(os.homedir(), "AppData", "Roaming");
  return path.join(appData, ".minecraft");
}

async function latestJar() {
  const raw = await request(RELEASE_API, { Accept: "application/vnd.github+json" });
  const release = JSON.parse(raw.toString("utf8"));
  const asset = (release.assets || []).find(item => item.name.endsWith(".jar") && item.name.toLowerCase().includes("gorilla"));
  if (!asset) throw new Error("В последнем GitHub Release не найден JAR Gorilla Client. Сначала опубликуйте релиз мода.");
  return { url: asset.browser_download_url, name: asset.name, tag: release.tag_name };
}

async function installMod() {
  const release = await latestJar();
  const data = await request(release.url, { Accept: "application/octet-stream" });
  const mods = path.join(minecraftDir(), "mods");
  fs.mkdirSync(mods, { recursive: true });
  const destination = path.join(mods, "gorilla-client-1.21.4.jar");
  fs.writeFileSync(destination, data);
  return { installed: true, destination, release: release.tag, bytes: data.length };
}

function createWindow() {
  const win = new BrowserWindow({
    width: 760,
    height: 540,
    minWidth: 700,
    minHeight: 500,
    backgroundColor: "#100e18",
    title: "Gorilla Client",
    autoHideMenuBar: true,
    webPreferences: {
      preload: path.join(__dirname, "preload.js"),
      contextIsolation: true,
      nodeIntegration: false,
      sandbox: true
    }
  });
  win.loadFile("index.html");
}

app.whenReady().then(() => {
  ipcMain.handle("gorilla:install", installMod);
  ipcMain.handle("gorilla:open-minecraft", () => shell.openExternal("minecraft://"));
  ipcMain.handle("gorilla:open-mods", () => shell.openPath(path.join(minecraftDir(), "mods")));
  ipcMain.handle("gorilla:open-releases", () => shell.openExternal(`https://github.com/${OWNER}/${REPO}/releases`));
  ipcMain.handle("gorilla:status", () => ({ minecraftDir: minecraftDir(), modsDir: path.join(minecraftDir(), "mods") }));
  createWindow();
  app.on("activate", () => { if (BrowserWindow.getAllWindows().length === 0) createWindow(); });
});

app.on("window-all-closed", () => { if (process.platform !== "darwin") app.quit(); });
