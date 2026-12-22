const { contextBridge, ipcRenderer } = require("electron");
contextBridge.exposeInMainWorld("gorilla", {
  install: () => ipcRenderer.invoke("gorilla:install"),
  signIn: () => ipcRenderer.invoke("gorilla:signin"),
  launch: () => ipcRenderer.invoke("gorilla:launch"),
  openMods: () => ipcRenderer.invoke("gorilla:open-mods"),
  openGameFolder: () => ipcRenderer.invoke("gorilla:open-game-folder"),
  status: () => ipcRenderer.invoke("gorilla:status"),
  onLog: callback => ipcRenderer.on("gorilla:log", (_event,line)=>callback(line)),
  onGameClosed: callback => ipcRenderer.on("gorilla:game-closed", (_event,code)=>callback(code))
});
