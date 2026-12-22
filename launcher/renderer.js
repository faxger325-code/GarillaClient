const status=document.getElementById("status");
const navButtons=[...document.querySelectorAll("[data-page]")];
const pages={home:document.getElementById("home-page"),settings:document.getElementById("settings-page")};
const homeAction=document.getElementById("home-action");
let state={installed:false,signedIn:false,running:false};
function showPage(name){Object.entries(pages).forEach(([key,page])=>page.classList.toggle("active",key===name));navButtons.forEach(b=>b.classList.toggle("active",b.dataset.page===name));document.getElementById("page-title").textContent=name==="home"?"Home":"Settings";document.getElementById("section-label").textContent=name==="home"?"GORILLA CLIENT":"PREFERENCES";}
navButtons.forEach(b=>b.addEventListener("click",()=>showPage(b.dataset.page)));
function report(message){status.textContent=message;}
function render(info){state={...state,...info};document.getElementById("path").textContent=info.gameDir;document.getElementById("install-state").textContent=state.installed?"GORILLA CLIENT INSTALLED":"GORILLA CLIENT NOT INSTALLED";homeAction.textContent=state.installed?(state.running?"GAME RUNNING":"▶  PLAY"):"⬇  DOWNLOAD";document.getElementById("signin").textContent=state.signedIn?("Аккаунт: "+(state.player||"подключён")):"Войти через Microsoft";if(!state.running)report(state.installed?"Gorilla Client установлен. Войди в Microsoft и нажми PLAY.":"Нажми DOWNLOAD, чтобы установить Gorilla Client.");}
async function refresh(){try{render(await window.gorilla.status());}catch(e){report("Ошибка проверки: "+e.message);}}
async function installClient(button){button.disabled=true;report("Загружаю Gorilla Client…");try{const result=await window.gorilla.install();await refresh();report("Gorilla Client установлен: "+result.release);}catch(e){report("Ошибка загрузки: "+e.message);}finally{button.disabled=false;}}
homeAction.addEventListener("click",async()=>{if(!state.installed){await installClient(homeAction);return;}if(!state.signedIn){report("Сначала войди через Microsoft.");return;}homeAction.disabled=true;report("Подготавливаю Fabric и запускаю Minecraft 1.21.11…");try{await window.gorilla.launch();report("Minecraft запускается…");}catch(e){report("Не удалось запустить игру: "+e.message);}finally{homeAction.disabled=false;await refresh();}});
document.getElementById("signin").addEventListener("click",async()=>{const b=document.getElementById("signin");b.disabled=true;report("Открываю безопасный вход Microsoft…");try{const result=await window.gorilla.signIn();state.signedIn=true;state.player=result.player;report("Вход выполнен: "+result.player);await refresh();}catch(e){report("Вход не выполнен: "+e.message);}finally{b.disabled=false;}});
document.getElementById("settings-install").addEventListener("click",e=>installClient(e.currentTarget));
document.getElementById("mods").addEventListener("click",()=>window.gorilla.openMods());
document.getElementById("game-folder").addEventListener("click",()=>window.gorilla.openGameFolder());
window.gorilla.onLog(line=>report(String(line).slice(-1800)));
window.gorilla.onGameClosed(code=>{state.running=false;report("Minecraft завершил работу. Код: "+code);refresh();});
refresh();
