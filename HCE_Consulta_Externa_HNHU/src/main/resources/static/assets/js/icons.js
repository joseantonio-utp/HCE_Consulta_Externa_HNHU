const paths = {
  buscar: '<circle cx="11" cy="11" r="7"/><path d="m20 20-4-4"/>',
  libro: '<path d="M4 19a2 2 0 0 1 2-2h14M6 3h14v18H6a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2Z"/><path d="M9 7h6m-6 4h4"/>',
  historial: '<path d="M4 10a8 8 0 1 1 1 6M4 4v6h6m2-3v5l3 2"/>',
  usuario: '<circle cx="12" cy="7" r="3"/><path d="M5 21v-2a5 5 0 0 1 5-5h4a5 5 0 0 1 5 5v2"/>',
  salir: '<path d="M10 17l5-5-5-5m5 5H3m10-8h7a1 1 0 0 1 1 1v14a1 1 0 0 1-1 1h-7"/>',
  documento: '<path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8Z"/><path d="M14 2v6h6M8 13h8m-8 4h8"/>',
  bien: '<rect x="4" y="3" width="16" height="18" rx="2"/><path d="m8 12 3 3 5-5"/>',
  parcial: '<rect x="4" y="3" width="16" height="18" rx="2"/><path d="M8 9h8m-8 5h4"/>',
  pendiente: '<circle cx="12" cy="12" r="8.5"/><path d="M12 7.5v5h3.5"/>',
  descargar: '<path d="M12 3v11m-4-4 4 4 4-4M4 15v4a1 1 0 0 0 1 1h14a1 1 0 0 0 1-1v-4"/>',
  imprimir: '<path d="M6 8V3h12v5M6 17H5a2 2 0 0 1-2-2v-4a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2v4a2 2 0 0 1-2 2h-1M6 14h12v7H6z"/>',
  agregar: '<path d="M12 5v14M5 12h14"/>',
  edificio: '<path d="M3 21h18M6 21V5h12v16M9 8h6m-3-3v6m-3 4h1m4 0h1m-4 6v-3h2v3"/>'
};

export function icon(name) {
  return `<svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true" focusable="false">${paths[name]}</svg>`;
}
