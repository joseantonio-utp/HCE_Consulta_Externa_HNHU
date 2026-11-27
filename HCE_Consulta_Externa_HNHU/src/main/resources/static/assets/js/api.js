export class ApiError extends Error {
  constructor(status, message) {
    super(message);
    this.status = status;
  }
}

async function request(url, options = {}, {redirect = true} = {}) {
  let response;
  try {
    response = await fetch(url, { credentials: "same-origin", cache: "no-store", ...options });
  } catch (error) {
    if (error.name === "AbortError") throw error;
    throw new ApiError(0, "No se pudo conectar con el servidor. Intenta de nuevo.");
  }
  if (response.ok) return response;
  if (response.status === 401 && redirect) location.replace("/login.html");
  const error = await response.json().catch(() => ({}));
  throw new ApiError(response.status, error.mensaje || "No se pudo completar la solicitud.");
}

export async function get(url, signal, redirect = true) {
  return (await request(url, { signal }, {redirect})).json();
}

export async function post(url, body, {json = false, redirect = true} = {}) {
  const csrf = await get("/api/auth/csrf", undefined, redirect);
  const headers = {[csrf.encabezado]: csrf.token};
  if (json) headers["Content-Type"] = "application/json";
  const response = await request(url, {
    method: "POST", headers, body: json ? JSON.stringify(body) : body
  }, {redirect});
  return response.status === 204 ? null : response.json();
}

export function params(values) {
  return new URLSearchParams(Object.entries(values).filter(([, value]) => value !== "")).toString();
}

export async function download(url, fileName, signal) {
  const response = await request(url, {signal});
  const file = URL.createObjectURL(await response.blob());
  const link = document.createElement("a");
  link.href = file;
  link.download = fileName;
  document.body.append(link);
  link.click();
  link.remove();
  setTimeout(() => URL.revokeObjectURL(file), 30000);
}
