const { contextBridge, ipcRenderer } = require("electron");

contextBridge.exposeInMainWorld("gorilla", {
  install: () => ipcRenderer.invoke("gorilla:install"),
  openMinecraft: () => ipcRenderer.invoke("gorilla:open-minecraft"),
  openMods: () => ipcRenderer.invoke("gorilla:open-mods"),
  openReleases: () => ipcRenderer.invoke("gorilla:open-releases"),
  status: () => ipcRenderer.invoke("gorilla:status")
});
