const { contextBridge, ipcRenderer } = require("electron");

contextBridge.exposeInMainWorld("backend", {
  request: (payload) => ipcRenderer.invoke("api:request", payload),
});
