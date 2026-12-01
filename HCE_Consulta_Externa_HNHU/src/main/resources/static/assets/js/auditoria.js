import {get, params} from "./api.js";
import {acciones, boton, coleccion, encabezado, esc, estado, fechaHora, opciones, roles, tablas} from "./ui.js";

function fila(a) {
  return `<tr><td class="fecha-visible">${fechaHora(a.fechaHora)}</td>
    <td>${esc(a.usuario)}<br><span class="secundario">${esc(roles[a.rol])}</span></td>
    <th scope="row">${esc(acciones[a.accion])}</th>
    <td>${a.historiaId ? `<a href="#historia/${a.historiaId}">${esc(a.historiaId)}</a>` : "—"}</td>
    <td>${estado(a.resultado)}</td></tr>`;
}

export function auditoria(root, signal) {
  root.innerHTML = encabezado("Historial de consultas", "Revisa quién descargó archivos clínicos y cuándo.")
    + `<section class="panel pad" aria-label="Filtros de auditoría">
      <form class="form-linea" id="filtros">
        <label class="fecha">Desde<input type="date" name="desde"></label>
        <label class="fecha">Hasta<input type="date" name="hasta"></label>
        <label>Usuario<input name="usuario" minlength="1" maxlength="40" autocomplete="off"></label>
        <label>Acción<select name="accion">${opciones(acciones, "Todas")}</select></label>
        <div class="botones">${boton("Filtrar", "buscar", 'type="submit"')}
          <button class="boton" type="reset">Limpiar</button></div>
      </form><p class="aviso">Fechas y horas de Lima.</p>
    </section>`
    + tablas({title: "Registro de actividad", columns: ["Fecha y hora", "Usuario y rol", "Acción", "ID de HC",
      "Resultado"]});
  const form = root.querySelector("#filtros");
  let filtros = {};
  const load = coleccion(root, {
    signal, fetchPage: (page, cancel) => get(`/api/auditoria?${params({...filtros, page})}`, cancel),
    render: fila, empty: "No hay eventos para los filtros seleccionados."
  });
  form.addEventListener("submit", event => {
    event.preventDefault();
    filtros = Object.fromEntries(new FormData(form));
    load();
  }, {signal});
  form.addEventListener("reset", () => { filtros = {}; load(); }, {signal});
}