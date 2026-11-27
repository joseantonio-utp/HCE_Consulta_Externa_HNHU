import {download, get} from "./api.js";
import {aviso, boton, dialogo, encabezado, esc, estado, fecha, pintarFilas, tablas, plantillaDialogo} from "./ui.js";

export function historia(root, signal, id, sesion) {
  const medico = sesion.rol === "MEDICO";
  root.innerHTML = '<a class="regresar" href="#buscar">Volver a historias clínicas</a>'
    + encabezado("Historia clínica", "", medico ? boton("Imprimir historia", "imprimir", 'type="button" id="imprimir" disabled') : "")
    + `<section class="panel pad" aria-labelledby="titulo-ficha">
      <h2 id="titulo-ficha">Datos del paciente</h2>
      <p id="ficha-status" class="aviso" role="status">Cargando historia…</p>
      <dl class="ficha" hidden></dl>
      <p id="pdf-status" class="aviso" role="status" hidden></p>
    </section>`
    + tablas({title: "Documentos de la historia", columns: medico ? ["Documento", "Fecha", "Estado", "Acciones"]
      : ["Documento", "Fecha", "Estado"], counter: false})
    + (medico ? plantillaDialogo() : "");
  const status = root.querySelector("#ficha-status");
  const docStatus = root.querySelector("[data-list-status]");
  const imprimir = root.querySelector("#imprimir");
  aviso(docStatus, "Cargando documentos…");

  async function cargar() {
    const [ficha, documentos] = await Promise.allSettled([
      get(`/api/historias/${id}`, signal), get(`/api/historias/${id}/documentos`, signal)
    ]);
    if (signal.aborted) return;
    if (ficha.status === "fulfilled") {
      const h = ficha.value;
      root.querySelector("h1").textContent = `Historia ${h.numero}`;
      const dl = root.querySelector("dl");
      const datos = [["Apellidos y nombres", `${h.apellidos}, ${h.nombres}`], ["DNI", h.dni],
        ["Fecha de nacimiento", fecha(h.nacimiento)], ["N.º de historia clínica", h.numero], ["Servicio", h.servicio]];
      dl.innerHTML = datos.map(([label, value]) => `<div><dt>${label}</dt><dd>${esc(value)}</dd></div>`).join("")
        + `<div><dt>Estado de digitalización</dt><dd>${estado(h.estado)}</dd></div>`;
      dl.hidden = false;
      aviso(status, "");
      if (medico) imprimir.disabled = false;
    } else {
      aviso(status, ficha.reason.message, "error");
    }
    if (documentos.status === "fulfilled") {
      pintarFilas(root, documentos.value.map(doc => `<tr>
        <th scope="row">${esc(doc.titulo)}</th><td class="fecha-visible">${fecha(doc.fecha)}</td>
        <td>${estado(doc.estado)}</td>
        ${medico ? `<td class="accion-celda">${doc.estado === "DISPONIBLE"
          ? `<button type="button" class="boton mini" data-documento="${doc.id}" aria-label="Ver contenido de ${esc(doc.titulo)}">Ver contenido</button>`
          : ""}</td>` : ""}
      </tr>`), "Esta historia todavía no tiene documentos registrados.");
    } else {
      aviso(docStatus, documentos.reason.message, "error");
    }
  }
  cargar();

  if (!medico) return;
  const modal = dialogo(root);
  const dialog = root.querySelector("dialog");
  let consulta = 0;
  dialog.addEventListener("close", () => { consulta++; }, {signal});
  root.querySelector("tbody").addEventListener("click", async event => {
    const button = event.target.closest("[data-documento]");
    if (!button) return;
    const request = ++consulta;
    const box = modal.abrir("Documento clínico");
    box.innerHTML = '<p class="aviso" role="status">Cargando contenido…</p>';
    try {
      const doc = await get(`/api/documentos/${button.dataset.documento}`, signal);
      if (signal.aborted || request !== consulta) return;
      modal.abrir(doc.titulo);
      box.innerHTML = `<p class="secundario">${fecha(doc.fecha)}</p>
        <p class="documento-texto">${esc(doc.contenido)}</p>`;
    } catch (error) {
      if (!signal.aborted && request === consulta) aviso(box.querySelector("p"), error.message, "error");
    }
  }, {signal});

  imprimir.addEventListener("click", async () => {
    const status = root.querySelector("#pdf-status");
    imprimir.disabled = true;
    aviso(status, "Generando PDF…");
    try {
      await download(`/api/historias/${id}/pdf`, `historia-${id}.pdf`, signal);
      aviso(status, "PDF generado y descargado.", "exito");
    } catch (error) {
      if (!signal.aborted) aviso(status, error.message, "error");
    } finally {
      imprimir.disabled = false;
    }
  }, {signal});
}
