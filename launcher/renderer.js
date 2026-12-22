const status=document.getElementById("status");
const navButtons=[...document.querySelectorAll("[data-page]")];
const pages={home:document.getElementById("home-page"),settings:document.getElementById("settings-page")};
const homeAction=document.getElementById("home-action");
let state={installed:false,modInstalled:false,fabricInstalled:false,signedIn:false,running:false};

function showPage(name){
  Object.entries(pages).forEach(([key,page])=>page.classList.toggle("active",key===name));
  navButtons.forEach(b=>b.classList.toggle("active",b.dataset.page===name));
  document.getElementById("page-title").textContent=name==="home"?"Home":"Settings";
  document.getElementById("section-label").textContent=name==="home"?"GORILLA CLIENT":"PREFERENCES";
}
navButtons.forEach(b=>b.addEventListener("click",()=>showPage(b.dataset.page)));
function report(message){status.textContent=message;}

function render(info){
  state={...state,...info};
  document.getElementById("path").textContent=info.gameDir||"Путь недоступен";
  const label=document.getElementById("install-state");
  if(state.installed) label.textContent="GORILLA CLIENT READY";
  else if(state.modInstalled) label.textContent="FABRIC NOT INSTALLED";
  else if(state.fabricInstalled) label.textContent="GORILLA MOD NOT INSTALLED";
  else label.textContent="GORILLA CLIENT NOT INSTALLED";

  homeAction.textContent=state.installed?(state.running?"GAME RUNNING":"▶  PLAY"):"⬇  DOWNLOAD";
  document.getElementById("signin").textContent=state.signedIn?("Аккаунт: "+(state.player||"подключён")):"Войти через Microsoft";
  if(!state.running){
    if(state.installed) report("Gorilla Client установлен. Войди через Microsoft и нажми PLAY.");
    else report("Нажми DOWNLOAD: лаунчер установит мод Gorilla Client и Fabric для Minecraft 1.21.11.");
  }
}

async function refresh(){
  try{render(await window.gorilla.status());}
  catch(e){report("Ошибка проверки: "+e.message);}
}

async function installClient(button){
  button.disabled=true;
  report("Устанавливаю Gorilla Client и Fabric…");
  try{
    const result=await window.gorilla.install();
    await refresh();
    report("Установка завершена. Папка игры: "+result.gameDir);
  }catch(e){
    await refresh();
    report("Ошибка установки: "+e.message);
  }finally{button.disabled=false;}
}

homeAction.addEventListener("click",async()=>{
  if(!state.installed){await installClient(homeAction);return;}
  if(!state.signedIn){report("Сначала войди через Microsoft.");return;}
  homeAction.disabled=true;
  report("Проверяю Java и подготавливаю Minecraft 1.21.11…");
  try{
    await window.gorilla.launch();
    report("Команда запуска передана. Загружаются файлы Minecraft, если их ещё нет…");
  }catch(e){report("Не удалось запустить игру: "+e.message);}
  finally{homeAction.disabled=false;await refresh();}
});

document.getElementById("signin").addEventListener("click",async()=>{
  const b=document.getElementById("signin");
  b.disabled=true;
  report("Открываю безопасный вход Microsoft…");
  try{
    const result=await window.gorilla.signIn();
    state.signedIn=true;
    state.player=result.player;
    report("Вход выполнен: "+result.player);
    await refresh();
  }catch(e){
    const detail = e && typeof e.message === "string" ? e.message :
      typeof e === "string" ? e :
      e && typeof e === "object" ? JSON.stringify(e) : String(e);
    report("Вход не выполнен: "+detail);
  }
  finally{b.disabled=false;}
});

document.getElementById("settings-install").addEventListener("click",e=>installClient(e.currentTarget));
document.getElementById("mods").addEventListener("click",()=>window.gorilla.openMods());
document.getElementById("game-folder").addEventListener("click",()=>window.gorilla.openGameFolder());
window.gorilla.onLog(line=>report(String(line).slice(-1800)));
window.gorilla.onGameClosed(code=>{
  state.running=false;
  report("Minecraft завершил работу. Код: "+code);
  refresh();
});
refresh();
