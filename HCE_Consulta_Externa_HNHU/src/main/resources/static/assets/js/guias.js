import {download, get, params, post} from "./api.js";
import {icon} from "./icons.js";
import {aviso, boton, categorias, coleccion, dialogo, encabezado, esc, fecha, opciones, plantillaDialogo, tablas} from "./ui.js";

function fila(g) {
  return `<tr><th scope="row">${esc(g.titulo)}</th>
    <td>${esc(categorias[g.categoria])}</td><td class="numero">${esc(g.version)}</td>
    <td class="fecha-visible">${fecha(g.fechaVigencia)}</td><td class="accion-celda">
      <button type="button" class="boton mini" data-guia="${g.id}" aria-label="Descargar PDF de ${esc(g.titulo)}">
        ${icon("descargar")} PDF
      </button></td></tr>`;
}

export function guias(root, signal, sesion) {
  const puedeSubir = sesion.rol === "ARCHIVO" || sesion.rol === "ADMINISTRATIVO";
  root.innerHTML = encabezado("Repositorio de guías", "Consulta guías clínicas y de procedimientos de digitalización.",
      puedeSubir ? boton("Subir guía", "agregar", 'id="subir-guia" type="button"') : "")
    + `<section class="panel pad" aria-label="Filtros de guías"><form class="form-linea" id="filtros">
      <label class="buscar-campo">Título<input type="search" name="q" maxlength="140" autocomplete="off" placeholder="Buscar por título"></label>
      <label>Categoría<select name="categoria">${opciones(categorias, "Todas")}</select></label>
      <div class="botones">${boton("Buscar", "buscar", 'type="submit"')}
      <button class="boton" type="reset">Limpiar</button></div>
    </form><p class="aviso" id="guia-status" role="status" hidden></p></section>`
    + tablas({title: "Guías disponibles", columns: ["Guía", "Categoría", "Versión", "Fecha de vigencia", "Acciones"]})
    + (puedeSubir ? plantillaDialogo() : "");
  const form = root.querySelector("#filtros");
  const status = root.querySelector("#guia-status");
  let filtros = {};
  const load = coleccion(root, {
    signal, fetchPage: (page, cancel) => get(`/api/guias?${params({...filtros, page})}`, cancel),
    render: fila, empty: "No hay guías que coincidan con los filtros."
  });
  form.addEventListener("submit", event => {
    event.preventDefault();
    filtros = Object.fromEntries(new FormData(form));
    load();
  }, {signal});
  form.addEventListener("reset", () => { filtros = {}; load(); }, {signal});
  root.querySelector("tbody").addEventListener("click", async event => {
    const button = event.target.closest("[data-guia]");
    if (!button) return;
    const id = button.dataset.guia;
    button.disabled = true;
    aviso(status, "Descargando guía…");
    try {
      await download(`/api/guias/${id}/descargar`, `guia-${id}.pdf`, signal);
      aviso(status, "Guía descargada.", "exito");
    } catch (error) {
      if (!signal.aborted) aviso(status, error.message, "error");
    } finally {
      button.disabled = false;
    }
  }, {signal});

  if (!puedeSubir) return;
  const modal = dialogo(root);
  root.querySelector("#subir-guia").addEventListener("click", () => {
    const body = modal.abrir("Subir guía");
    body.innerHTML = `<form class="form-vertical">
      <label>Título<input name="titulo" maxlength="140" required></label>
      <label>Categoría<select name="categoria" required>${opciones(categorias, "Selecciona una categoría")}</select></label>
      <label>Versión<input name="version" maxlength="24" required></label>
      <label>Fecha de vigencia<input type="date" name="fechaVigencia" required></label>
      <label>Archivo PDF<input type="file" name="archivo" accept=".pdf,application/pdf" required aria-describedby="limite-pdf"></label>
      <p class="secundario" id="limite-pdf">Tamaño máximo de 10 MB.</p>
      <p role="status" class="aviso" data-upload-status hidden></p>
      <div class="botones">${boton("Guardar guía", "agregar", 'type="submit"')}</div>
    </form>`;
    const upload = body.querySelector("form");
    upload.elements.titulo.focus();
    upload.addEventListener("submit", async event => {
      event.preventDefault();
      const mensaje = upload.querySelector("[data-upload-status]");
      if (upload.elements.archivo.files[0].size > 10 * 1024 * 1024) {
        aviso(mensaje, "El archivo supera el límite de 10 MB.", "error");
        return;
      }
      const submit = upload.querySelector("button");
      submit.disabled = true;
      aviso(mensaje, "Guardando guía…");
      try {
        await post("/api/guias", new FormData(upload));
        if (signal.aborted) return;
        modal.cerrar();
        aviso(status, "Guía guardada correctamente.", "exito");
        form.reset();
      } catch (error) {
        if (!signal.aborted) aviso(mensaje, error.message, "error");
      } finally {
        submit.disabled = false;
      }
    }, {signal});
  }, {signal});
}
