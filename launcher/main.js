const { app, BrowserWindow, ipcMain, shell } = require("electron");
const fs = require("node:fs");
const path = require("node:path");
const https = require("node:https");
const crypto = require("node:crypto");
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

function authErrorText(value) {
  if (typeof value === "string") return value;
  if (value instanceof Error) return value.message || value.name;
  if (value && typeof value === "object") {
    for (const key of ["message", "error_description", "reason", "error", "code"]) {
      if (typeof value[key] === "string" && value[key]) return value[key];
    }
    try {
      return JSON.stringify(value, (key, item) =>
        /token|secret|authorization|cookie/i.test(key) ? "[скрыто]" : item
      ).slice(0, 1200);
    } catch {}
  }
  return String(value);
}

async function signIn() {
  let stage = "подготовка авторизации";
  account = null;
  try {
    const auth = new Auth("select_account");
    auth.on("load", (asset, message) => {
      stage = typeof message === "string" && message ? message : String(asset);
      log("Microsoft: " + stage);
    });

    stage = "открытие окна Microsoft";
    const xbox = await auth.launch("electron");

    stage = "получение профиля Minecraft";
    const session = await xbox.getMinecraft();

    stage = "проверка лицензии Minecraft Java";
    const owned = await session.entitlements();
    if (!owned.some(x => x === "game_minecraft" || x === "product_minecraft")) {
      throw new Error("У этого Microsoft-аккаунта не найдена лицензия Minecraft Java.");
    }

    if (!session.profile?.name) {
      throw new Error("Microsoft вернула пустой профиль Minecraft.");
    }
    account = session;
    log("Microsoft: вход выполнен для " + account.profile.name);
    return { signedIn: true, player: account.profile.name };
  } catch (error) {
    account = null;
    const details = authErrorText(error);
    log("Ошибка авторизации (" + stage + "): " + details);
    throw new Error("Не удалось выполнить вход (" + stage + "): " + details);
  }
}

function javaExecutable() {
  if (process.env.JAVA_HOME) {
    const candidate = path.join(process.env.JAVA_HOME, "bin", process.platform === "win32" ? "java.exe" : "java");
    if (fs.existsSync(candidate)) return candidate;
  }
  return "java";
}

async function javaVersion(java) {
  return new Promise((resolve, reject) => {
    const child = spawn(java, ["-version"], { windowsHide: true });
    let output = "";
    child.stdout.on("data", d => output += d.toString());
    child.stderr.on("data", d => output += d.toString());
    child.on("error", () => reject(new Error("Не удалось запустить Java.")));
    child.on("close", code => {
      if (code !== 0) return reject(new Error("Java завершилась с ошибкой."));
      const match = output.match(/version "(\d+)(?:\.(\d+))?/);
      resolve(match ? Number(match[1]) : 0);
    });
  });
}

async function verifyJava() {
  const candidates = [];
  if (process.env.JAVA_HOME) candidates.push(path.join(process.env.JAVA_HOME, "bin", "java.exe"));
  candidates.push("java");
  for (const candidate of candidates) {
    try { if (await javaVersion(candidate) >= 21) return candidate; } catch {}
  }

  const runtimeRoot = path.join(app.getPath("userData"), "runtime-java21");
  const marker = path.join(runtimeRoot, "java-path.txt");
  if (fs.existsSync(marker)) {
    const saved = fs.readFileSync(marker, "utf8").trim();
    try { if (saved && await javaVersion(saved) >= 21) return saved; } catch {}
  }

  log("Java 21 не найдена. Загружаю портативную Java автоматически…");
  const api = "https://api.adoptium.net/v3/assets/latest/21/hotspot?architecture=x64&image_type=jre&os=windows&vendor=eclipse";
  const assets = JSON.parse((await request(api, { Accept: "application/json" })).toString("utf8"));
  const pkg = assets?.[0]?.binary?.package;
  if (!pkg?.link || !pkg?.checksum) throw new Error("Adoptium не вернул проверенный архив Java 21.");
  const archive = await request(pkg.link);
  const digest = crypto.createHash("sha256").update(archive).digest("hex");
  if (digest.toLowerCase() !== pkg.checksum.toLowerCase()) throw new Error("Контрольная сумма Java 21 не совпала. Загрузка отменена.");

  fs.mkdirSync(runtimeRoot, { recursive: true });
  const zipPath = path.join(runtimeRoot, "java21.zip");
  const extractPath = path.join(runtimeRoot, "unpacked");
  fs.writeFileSync(zipPath, archive);
  fs.rmSync(extractPath, { recursive: true, force: true });
  fs.mkdirSync(extractPath, { recursive: true });
  await new Promise((resolve, reject) => {
    const ps = spawn("powershell.exe", ["-NoProfile", "-NonInteractive", "-Command",
      "Expand-Archive -LiteralPath '" + zipPath.replace(/'/g, "''") + "' -DestinationPath '" + extractPath.replace(/'/g, "''") + "' -Force"], { windowsHide: true });
    let err = "";
    ps.stderr.on("data", d => err += d.toString());
    ps.on("error", reject);
    ps.on("close", code => code === 0 ? resolve() : reject(new Error("Не удалось распаковать Java 21: " + err.slice(-500))));
  });

  function findJava(dir, depth = 0) {
    if (depth > 4) return null;
    for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
      const full = path.join(dir, entry.name);
      if (entry.isFile() && entry.name.toLowerCase() === "java.exe" && path.basename(path.dirname(full)).toLowerCase() === "bin") return full;
      if (entry.isDirectory()) { const found = findJava(full, depth + 1); if (found) return found; }
    }
    return null;
  }
  const java = findJava(extractPath);
  if (!java || await javaVersion(java) < 21) throw new Error("Загруженный runtime Java 21 не прошёл проверку.");
  fs.writeFileSync(marker, java, "utf8");
  try { fs.unlinkSync(zipPath); } catch {}
  log("Портативная Java 21 установлена.");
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
