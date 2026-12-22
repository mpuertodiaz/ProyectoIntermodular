// =========================================================
// MindSprint - Conexión con la API
// La dirección de la API solo está escrita aquí. Todas las páginas
// cargan este fichero antes que su propio JavaScript.
// =========================================================

const API_URL = "http://localhost:8080/api";

// ---------- Sesión (el token se guarda en sessionStorage) ----------
// sessionStorage se borra al cerrar la pestaña.

function guardarSesion(token, usuario) {
    sessionStorage.setItem("token", token);
    sessionStorage.setItem("usuario", JSON.stringify(usuario));
}

function obtenerToken() {
    return sessionStorage.getItem("token");
}

function obtenerUsuario() {
    const texto = sessionStorage.getItem("usuario");
    return texto ? JSON.parse(texto) : null;
}

function cerrarSesion() {
    sessionStorage.removeItem("token");
    sessionStorage.removeItem("usuario");
    location.href = "login.html";
}

// Si no hay sesión, vuelve al login (se usa al principio de las páginas protegidas)
function exigirSesion() {
    if (!obtenerToken()) {
        location.href = "login.html";
    }
}

// ---------- Peticiones a la API ----------
// Añade el token si hay sesión, convierte la respuesta a JSON y,
// si la API dice 401 (token caducado o falso), vuelve al login.
// Si la API devuelve un error, lanza un Error con el mensaje de la API (json.error).

async function peticionApi(ruta, opciones = {}) {
    const cabeceras = { "Content-Type": "application/json" };
    const token = obtenerToken();
    if (token) {
        cabeceras["Authorization"] = "Bearer " + token;
    }

    const respuesta = await fetch(API_URL + ruta, {
        method: opciones.method || "GET",
        headers: cabeceras,
        body: opciones.body ? JSON.stringify(opciones.body) : undefined,
    });

    const datos = await respuesta.json();

    if (respuesta.status === 401 && token) {
        cerrarSesion();
    }
    if (!respuesta.ok) {
        throw new Error(datos.error || "Error " + respuesta.status);
    }
    return datos;
}

// ---------- Utilidades ----------

// Evita que un texto que viene de la base de datos (por ejemplo un alias)
// se interprete como HTML al pintarlo con innerHTML
function escaparHtml(texto) {
    const div = document.createElement("div");
    div.textContent = texto;
    return div.innerHTML;
}

// 1625 -> "1.625"
function formatearNumero(numero) {
    return Number(numero).toLocaleString("es-ES", { useGrouping: "always" });
}
