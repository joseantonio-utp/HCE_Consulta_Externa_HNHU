import {icon} from "./icons.js";

const entidades = {"&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"};
export const esc = value => String(value ?? "").replace(/[&<>"']/g, match => entidades[match]);
export const roles = {MEDICO: "Médico", ARCHIVO: "Archivo", ADMINISTRATIVO: "Administrativo"};
export const categorias = {CLINICA: "Clínica", DIGITALIZACION: "Digitalización"};
export const acciones = {
  BUSCAR_HISTORIAS: "Buscar historias",
  CONSULTAR_HISTORIA: "Consultar historia",
  LISTAR_DOCUMENTOS: "Listar documentos",
  CONSULTAR_DOCUMENTO: "Consultar documento",
  IMPRIMIR_HISTORIA: "Imprimir historia",
  SUBIR_GUIA: "Subir guía",
  DESCARGAR_GUIA: "Descargar guía",
  CONSULTAR_AUDITORIA: "Consultar auditoría"
};

const estados = {
  DIGITALIZADO: ["Digitalizado", "bien"],
  PARCIAL: ["Parcial", "atencion"],
  PENDIENTE_INDEXACION: ["Pendiente de indexación", "neutro"],
  DISPONIBLE: ["Disponible", "bien"],
  EXITOSO: ["Exitoso", "bien"],
  SIN_RESULTADOS: ["Sin resultados", "neutro"],
  DENEGADO: ["Denegado", "error"],
  NO_ENCONTRADO: ["No encontrado", "neutro"],
  NO_DISPONIBLE: ["No disponible", "atencion"],
  ERROR: ["Error", "error"]
};

const fechaPe = new Intl.DateTimeFormat("es-PE", {
  day: "2-digit", month: "2-digit", year: "numeric", timeZone: "UTC"
});
const horaLima = new Intl.DateTimeFormat("es-PE", {
  dateStyle: "short", timeStyle: "medium", hour12: false, timeZone: "America/Lima"
});

export const fecha = iso => fechaPe.format(new Date(`${iso}T00:00:00Z`));
export const fechaHora = iso => horaLima.format(new Date(iso));

export function estado(valor) {
  const [texto, color] = estados[valor] || [valor, "neutro"];
  return `<span class="estado ${color}">${esc(texto)}</span>`;
}

export function aviso(elemento, mensaje, tipo = "") {
  elemento.textContent = mensaje;
  elemento.className = `aviso ${tipo}`;
  elemento.hidden = !mensaje;
}

export function encabezado(titulo, bajada = "", accion = "") {
  return `<header class="page-head">
    <div><h1 tabindex="-1">${esc(titulo)}</h1>${bajada ? `<p class="subtitulo">${esc(bajada)}</p>` : ""}</div>
    ${accion}
  </header>`;
}

export function opciones(values, neutral = "") {
  const first = neutral ? `<option value="">${esc(neutral)}</option>` : "";
  return first + Object.entries(values).map(([key, text]) => `<option value="${esc(key)}">${esc(text)}</option>`).join("");
}

export function tablas({title, columns, counter = true}) {
  return `<section class="panel">
    <div class="panel-cab"><h2 id="titulo-tabla">${esc(title)}</h2>${counter ? '<p data-counter></p>' : ""}</div>
    <div class="tabla-caja" tabindex="0" role="region" aria-labelledby="titulo-tabla">
      <p data-list-status class="aviso" role="status" hidden></p>
      <table hidden><thead><tr>${columns.map((col, i) =>
        `<th scope="col"${i === columns.length - 1 && col === "Acciones" ? ' class="accion-celda"' : ""}>${esc(col)}</th>`
      ).join("")}</tr></thead><tbody></tbody></table>
    </div>
    ${counter ? `<div class="panel-pie" data-pager hidden><span data-position></span>
      <div class="botones"><button class="boton mini" type="button" data-prev>Anterior</button>
      <button class="boton mini" type="button" data-next>Siguiente</button></div></div>` : ""}
  </section>`;
}

export function pintarFilas(root, contenido, mensajeVacio) {
  const table = root.querySelector("table");
  table.querySelector("tbody").innerHTML = contenido.join("");
  table.hidden = contenido.length === 0;
  aviso(root.querySelector("[data-list-status]"), contenido.length ? "" : mensajeVacio);
}

export function coleccion(root, {signal, fetchPage, render, empty, start = 0, paged = () => {}}) {
  const status = root.querySelector("[data-list-status]");
  const table = root.querySelector("table");
  const pager = root.querySelector("[data-pager]");
  const counter = root.querySelector("[data-counter]");
  const prev = root.querySelector("[data-prev]");
  const next = root.querySelector("[data-next]");
  let page = start;
  let serial = 0;
  let enCurso;
  signal.addEventListener("abort", () => enCurso?.abort(), {once: true});

  async function load(target = 0) {
    enCurso?.abort();
    enCurso = new AbortController();
    const call = ++serial;
    aviso(status, "Cargando…");
    table.hidden = true;
    pager.hidden = true;
    counter.textContent = "";
    try {
      const result = await fetchPage(target, enCurso.signal);
      if (signal.aborted || call !== serial) return;
      if (result.paginas && result.pagina >= result.paginas) return load(result.paginas - 1);
      page = result.pagina;
      paged(page);
      counter.textContent = `${result.total} ${result.total === 1 ? "registro" : "registros"}`;
      pintarFilas(root, result.elementos.map(render), empty);
      if (!result.elementos.length) return;
      pager.hidden = false;
      root.querySelector("[data-position]").textContent = `Página ${page + 1} de ${result.paginas}`;
      prev.disabled = page === 0;
      next.disabled = page + 1 >= result.paginas;
    } catch (error) {
      if (!signal.aborted && call === serial && error.name !== "AbortError") aviso(status, error.message, "error");
    }
  }
  prev.addEventListener("click", () => load(page - 1), {signal});
  next.addEventListener("click", () => load(page + 1), {signal});
  load(page);
  return load;
}

export function dialogo(root) {
  const dialog = root.querySelector("dialog");
  return {
    abrir(title) {
      dialog.querySelector("h2").textContent = title;
      if (!dialog.open) dialog.showModal();
      return dialog.querySelector(".dialog-cuerpo");
    },
    cerrar() { dialog.close(); }
  };
}

export function plantillaDialogo() {
  return '<dialog aria-labelledby="dialog-titulo"><header class="dialog-cab"><h2 id="dialog-titulo"></h2>'
    + '<form method="dialog"><button class="boton mini" type="submit">Cerrar</button></form>'
    + '</header><div class="dialog-cuerpo"></div></dialog>';
}

export function boton(texto, glyph, attributes = "") {
  return `<button class="boton primario" ${attributes}>${icon(glyph)} ${esc(texto)}</button>`;
}
