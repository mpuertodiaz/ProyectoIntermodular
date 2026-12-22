// =========================================================
// MindSprint - Pantalla de inicio de sesión
// Envía email y contraseña a POST /api/auth/login, guarda el token
// y va al historial. Si la API responde 401, muestra su mensaje.
// =========================================================

// Si ya hay sesión, no hace falta volver a entrar
if (obtenerToken()) {
    location.href = "partidas.html";
}

const formulario = document.querySelector("#form-login");
const aviso = document.querySelector("#aviso-error");
const boton = document.querySelector("#boton-entrar");

formulario.addEventListener("submit", async (evento) => {
    evento.preventDefault();
    aviso.hidden = true;
    boton.disabled = true;
    boton.textContent = "Entrando...";

    const datos = {
        email: formulario.email.value,
        password: formulario.password.value,
    };

    try {
        const respuesta = await peticionApi("/auth/login", { method: "POST", body: datos });
        guardarSesion(respuesta.token, respuesta.usuario);
        location.href = "partidas.html";
    } catch (error) {
        // Mostramos el mensaje que devuelve la API ("Email o contraseña incorrectos")
        aviso.textContent = error.message === "Failed to fetch"
            ? "No se puede conectar con el servidor. ¿Está arrancado el backend?"
            : error.message;
        aviso.hidden = false;
        boton.disabled = false;
        boton.textContent = "Iniciar sesión";
    }
});
