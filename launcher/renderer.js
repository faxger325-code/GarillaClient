const status = document.getElementById("status");
const navButtons = [...document.querySelectorAll("[data-page]")];
const pages = {home: document.getElementById("home-page"), settings: document.getElementById("settings-page")};
function showPage(name) {
  Object.entries(pages).forEach(([key,page]) => page.classList.toggle("active", key === name));
  navButtons.forEach(button => button.classList.toggle("active", button.dataset.page === name));
  document.getElementById("page-title").textContent = name === "home" ? "Home" : "Settings";
  document.getElementById("section-label").textContent = name === "home" ? "GORILLA CLIENT" : "PREFERENCES";
}
navButtons.forEach(button => button.addEventListener("click", () => showPage(button.dataset.page)));
function report(message) { status.textContent = message; }
(async () => { try { const info = await window.gorilla.status(); document.getElementById("path").textContent = info.modsDir; } catch (error) { document.getElementById("path").textContent = error.message; } })();
async function installClient(button) {
  button.disabled = true; report("Проверяю последнюю версию на GitHub...");
  try { const result = await window.gorilla.install(); report(`Установлено: ${result.release}\nФайл: ${result.destination}\nРазмер: ${Math.round(result.bytes / 1024)} KB`); }
  catch (error) { report(`Не удалось установить: ${error.message}`); }
  finally { button.disabled = false; }
}
document.getElementById("install").addEventListener("click", event => installClient(event.currentTarget));
document.getElementById("settings-install").addEventListener("click", event => installClient(event.currentTarget));
document.getElementById("launch").addEventListener("click", () => window.gorilla.openMinecraft());
document.getElementById("mods").addEventListener("click", () => window.gorilla.openMods());
