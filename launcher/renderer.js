const status = document.getElementById("status");
const install = document.getElementById("install");
function report(message) { status.textContent = message; }
(async () => {
  try { const info = await window.gorilla.status(); document.getElementById("path").textContent = info.modsDir; }
  catch (error) { report(error.message); }
})();
install.addEventListener("click", async () => {
  install.disabled = true;
  report("Проверяю последнюю версию на GitHub...");
  try {
    const result = await window.gorilla.install();
    report(`Установлено: ${result.release}\nФайл: ${result.destination}\nРазмер: ${Math.round(result.bytes / 1024)} KB`);
  } catch (error) {
    report(`Не удалось установить: ${error.message}`);
  } finally { install.disabled = false; }
});
document.getElementById("launch").addEventListener("click", () => window.gorilla.openMinecraft());
document.getElementById("mods").addEventListener("click", () => window.gorilla.openMods());

// Build marker: trigger Windows launcher packaging workflow.
