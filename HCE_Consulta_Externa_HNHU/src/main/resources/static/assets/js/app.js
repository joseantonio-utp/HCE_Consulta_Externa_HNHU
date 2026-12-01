import {get, post} from "./api.js";
import {auditoria} from "./auditoria.js";
import {buscar} from "./buscar.js";
import {guias} from "./guias.js";
import {historia} from "./historia.js";
import {icon} from "./icons.js";
import {aviso, esc, roles} from "./ui.js";

const app = document.querySelector("#app");

function iniciar(sesion) {
  app.innerHTML = `<div class="estructura">
    <aside class="lateral">
      <div class="marca"><img src="/assets/hospital.svg" width="38" height="38" alt="">
        <div><strong>HCE HNHU</strong><span>Consulta externa</span></div>
      </div>
      <nav class="navegacion" aria-label="Menú principal">
        <a href="#buscar">${icon("buscar")} Historias clínicas</a>
        <a href="#guias">${icon("libro")} Guías</a>
        ${sesion.rol === "ADMINISTRATIVO" ? `<a href="#auditoria">${icon("historial")} Historial de consultas</a>` : ""}
      </nav>
      <div class="sesion">
        <div class="usuario"><span class="usuario-icono">${icon("usuario")}</span>
          <div><strong>${esc(sesion.nombre)}</strong><span>${esc(roles[sesion.rol])}</span></div></div>
        <button type="button" class="salir" id="salir">${icon("salir")} Cerrar sesión</button>
        <p id="sesion-status" class="aviso" role="status" hidden></p>
      </div>
    </aside>
    <div class="zona">
      <header class="barra">${icon("edificio")} <span>Hospital Nacional Hipólito Unanue</span></header>
      <main id="contenido" tabindex="-1"></main>
    </div>
  </div>`;

  const root = document.querySelector("#contenido");
  const nav = app.querySelector(".navegacion");
  const salir = app.querySelector("#salir");
  const sesionStatus = app.querySelector("#sesion-status");
  let controller;

  salir.addEventListener("click", async () => {
    salir.disabled = true;
    try {
      await post("/api/auth/logout");
      location.replace("/login.html");
    } catch (error) {
      sesionStatus.textContent = error.message;
      sesionStatus.hidden = false;
      salir.disabled = false;
    }
  });

  document.querySelector(".salto").addEventListener("click", event => {
    event.preventDefault();
    root.focus();
  });

  function ruta(focus = false) {
    controller?.abort();
    controller = new AbortController();
    const signal = controller.signal;
    const hash = location.hash.slice(1);
    const hc = /^historia\/([1-9]\d{0,17})$/.exec(hash);
    const view = hash === "guias" || hash === "auditoria" ? hash : "buscar";
    nav.querySelectorAll("a").forEach(link => {
      if (link.getAttribute("href") === `#${view}`) link.setAttribute("aria-current", "page");
      else link.removeAttribute("aria-current");
    });
    if (hc) historia(root, signal, hc[1], sesion);
    else if (view === "guias") guias(root, signal, sesion);
    else if (view === "auditoria" && sesion.rol === "ADMINISTRATIVO") auditoria(root, signal);
    else if (view === "auditoria") root.innerHTML = '<h1 tabindex="-1">Acceso restringido</h1><p class="subtitulo">La trazabilidad está disponible para el perfil administrativo.</p>';
    else buscar(root, signal);
    if (focus) {
      window.scrollTo(0, 0);
      root.querySelector("h1")?.focus({preventScroll: true});
    }
  }
  window.addEventListener("hashchange", () => ruta(true));
  window.addEventListener("pageshow", event => {
    if (event.persisted) location.reload();
  });
  ruta();
}

get("/api/auth/sesion").then(iniciar).catch(error => {
  if (error.status !== 401) aviso(app.querySelector(".inicio"), error.message, "error");
});
