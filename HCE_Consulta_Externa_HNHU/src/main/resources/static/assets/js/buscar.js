import {get, params} from "./api.js";
import {icon} from "./icons.js";
import {aviso, boton, coleccion, encabezado, esc, estado, tablas} from "./ui.js";

const memoria = {q: "", pagina: 0};
const indicadores = [
  ["digitalizadas", "Digitalizadas", "bien"],
  ["parciales", "Parciales", "parcial"],
  ["pendientes", "Pendientes de indexación", "pendiente"]
];

function fila(h) {
  return `<tr>
    <td class="numero"><a href="#historia/${h.id}" aria-label="Abrir historia ${esc(h.numero)}">${esc(h.numero)}</a></td>
    <th scope="row">${esc(h.apellidos)}, ${esc(h.nombres)}</th>
    <td class="numero">${esc(h.dni)}</td>
    <td>${esc(h.servicio)}</td><td>${estado(h.estado)}</td>
  </tr>`;
}

export function buscar(root, signal) {
  root.innerHTML = encabezado("Buscar historias clínicas",
    "Localiza un expediente por número de historia clínica, DNI o apellidos.")
    + `<div id="resumen" aria-live="polite"></div>
      <section class="panel pad" aria-label="Búsqueda de expedientes">
        <form class="form-linea" id="buscar-form">
          <label class="buscar-campo">N.º de historia clínica, DNI o apellidos
            <input type="search" name="q" maxlength="100" autocomplete="off" value="${esc(memoria.q)}"
              placeholder="Escribe el número, DNI o apellidos">
          </label>
          <div class="botones">${boton("Buscar", "buscar", 'type="submit"')}
            <button class="boton" type="reset">Limpiar</button></div>
        </form>
      </section>`
    + tablas({title: "Historias clínicas", columns: ["N.º de HC", "Paciente", "DNI", "Servicio", "Digitalización"]});

  const resumen = root.querySelector("#resumen");
  get("/api/historias/resumen", signal).then(info => {
    if (signal.aborted) return;
    resumen.innerHTML = `<dl class="resumen" aria-label="Estado de digitalización de historias clínicas">
      ${indicadores.map(([key, label, glyph]) => `<div class="panel indicador">
        <span class="indicador-icono" aria-hidden="true">${icon(glyph)}</span>
        <dt>${label}</dt><dd>${esc(info[key])}</dd></div>`).join("")}
    </dl>`;
  }).catch(error => {
    if (signal.aborted) return;
    const mensaje = document.createElement("p");
    aviso(mensaje, "No se pudo cargar el resumen.", "error");
    resumen.replaceChildren(mensaje);
  });

  const load = coleccion(root, {
    signal, start: memoria.pagina,
    fetchPage: (page, cancel) => get(`/api/historias?${params({q: memoria.q, page})}`, cancel),
    render: fila,
    empty: "No hay historias clínicas que coincidan con la búsqueda.",
    paged: page => { memoria.pagina = page; }
  });
  const form = root.querySelector("#buscar-form");
  form.addEventListener("submit", event => {
    event.preventDefault();
    memoria.q = form.elements.q.value.trim();
    load();
  }, {signal});
  form.addEventListener("reset", event => {
    event.preventDefault();
    form.elements.q.value = "";
    memoria.q = "";
    load();
  }, {signal});
}
