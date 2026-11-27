import {get, post} from "./api.js";
import {aviso} from "./ui.js";

const form = document.querySelector("#login");
const mensaje = document.querySelector("#mensaje");
const boton = form.querySelector("button");

get("/api/auth/sesion", undefined, false).then(() => location.replace("/")).catch(() => {});

form.addEventListener("submit", async event => {
  event.preventDefault();
  boton.disabled = true;
  aviso(mensaje, "Comprobando las credenciales…");
  try {
    const body = Object.fromEntries(new FormData(form));
    await post("/api/auth/login", body, {json: true, redirect: false});
    location.replace("/");
  } catch (error) {
    aviso(mensaje, error.message, "error");
    boton.disabled = false;
  }
});
