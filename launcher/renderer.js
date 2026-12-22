const status = document.getElementById("status");
const navButtons = [...document.querySelectorAll("[data-page]")];
const pages = {home: document.getElementById("home-page"), settings: document.getElementById("settings-page")};
const homeAction = document.getElementById("home-action");
let installed = false;

function showPage(name) {
  Object.entries(pages).forEach(([key,page]) => page.classList.toggle("active", key === name));
  navButtons.forEach(button => button.classList.toggle("active", button.dataset.page === name));
  document.getElementById("page-title").textContent = name === "home" ? "Home" : "Settings";
  document.getElementById("section-label").textContent = name === "home" ? "GORILLA CLIENT" : "PREFERENCES";
}
navButtons.forEach(button => button.addEventListener("click", () => showPage(button.dataset.page)));
function report(message) { status.textContent = message; }

function renderInstallState(info) {
  installed = !!info.installed;
  homeAction.textContent = installed ? "▶  PLAY" : "⬇  DOWNLOAD";
  homeAction.dataset.action = installed ? "play" : "download";
  document.getElementById("install-state").textContent = installed
    ? "GORILLA CLIENT INSTALLED"
    : "GORILLA CLIENT NOT INSTALLED";
  document.getElementById("settings-install").textContent = installed
    ? "Переустановить / обновить мод"
    : "Download Gorilla Client";
  if (installed) report("Мод найден в папке mods. Нажми PLAY, чтобы открыть Minecraft Launcher.");
  else report("Мод ещё не установлен. Нажми DOWNLOAD, чтобы загрузить его.");
}

async function refreshStatus() {
  try {
    const info = await window.gorilla.status();
    document.getElementById("path").textContent = info.modsDir;
    renderInstallState(info);
  } catch (error) {
    report("Не удалось проверить установку: " + error.message);
  }
}

async function installClient(button) {
  button.disabled = true;
  report("Подключаюсь к GitHub и загружаю Gorilla Client...");
  try {
    const result = await window.gorilla.install();
    await refreshStatus();
    report(`Загрузка завершена! Версия: ${result.release}\nФайл: ${result.destination}\nРазмер: ${Math.round(result.bytes / 1024)} KB\nТеперь нажми PLAY.`);
  } catch (error) {
    report("Не удалось скачать: " + error.message);
  } finally {
    button.disabled = false;
    await refreshStatus();
  }
}

homeAction.addEventListener("click", async () => {
  if (installed) {
    await window.gorilla.openMinecraft();
  } else {
    await installClient(homeAction);
  }
});
document.getElementById("settings-install").addEventListener("click", event => installClient(event.currentTarget));
document.getElementById("mods").addEventListener("click", () => window.gorilla.openMods());
refreshStatus();
