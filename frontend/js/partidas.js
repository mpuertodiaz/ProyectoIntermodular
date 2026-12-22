// =========================================================
// MindSprint - Historial de partidas (pantalla protegida)
// 1. GET /api/auth/yo                     -> nivel, racha y puntos del usuario
// 2. GET /api/usuarios/{id}/partidas      -> sus partidas con el minijuego (JOIN)
// Si no hay token o ha caducado, vuelve al login.
// =========================================================

exigirSesion();

// Icono y clase de color de cada categoría (las clases están en componentes.css)
const CATEGORIAS = {
    Memoria:  { icono: "M",  clase: "categoria-memoria" },
    Calculo:  { icono: "+",  clase: "categoria-calculo" },
    Atencion: { icono: "A",  clase: "categoria-atencion" },
    Verbal:   { icono: "Aa", clase: "categoria-verbal" },
    Logica:   { icono: "L",  clase: "categoria-logica" },
};

document.querySelector("#boton-salir").addEventListener("click", cerrarSesion);

cargarPagina();

async function cargarPagina() {
    try {
        const usuario = await peticionApi("/auth/yo");
        pintarResumen(usuario);

        const partidas = await peticionApi("/usuarios/" + usuario.id_usuario + "/partidas");
        pintarPartidas(partidas);
    } catch (error) {
        const aviso = document.querySelector("#aviso-error");
        aviso.textContent = error.message === "Failed to fetch"
            ? "No se puede conectar con el servidor. ¿Está arrancado el backend?"
            : error.message;
        aviso.hidden = false;
    }
}

function pintarResumen(usuario) {
    document.querySelector("#nombre-usuario").textContent = usuario.username;
    document.querySelector("#saludo").textContent = "Hola, " + usuario.username;
    document.querySelector("#dato-nivel").textContent = usuario.nivel_general;
    document.querySelector("#dato-racha").textContent =
        usuario.racha_actual + (usuario.racha_actual === 1 ? " día" : " días");
    document.querySelector("#dato-puntos").textContent = formatearNumero(usuario.puntos_totales);
}

function pintarPartidas(partidas) {
    const lista = document.querySelector("#lista-partidas");
    document.querySelector("#total-partidas").textContent =
        partidas.length + (partidas.length === 1 ? " partida" : " partidas");

    if (partidas.length === 0) {
        lista.innerHTML = '<p class="texto-suave">Todavía no has jugado ninguna partida.</p>';
        return;
    }

    lista.innerHTML = partidas.map((p) => {
        const categoria = CATEGORIAS[p.minijuego.categoria] || CATEGORIAS.Memoria;
        const fecha = new Date(p.fecha_partida);
        const dia = fecha.toLocaleDateString("es-ES", { day: "numeric", month: "short", year: "numeric" });
        const hora = fecha.toLocaleTimeString("es-ES", { hour: "2-digit", minute: "2-digit" });

        return `
            <article class="tarjeta tarjeta-partida ${categoria.clase}">
                <div class="tarjeta-partida-cabecera">
                    <span class="tarjeta-icono">${categoria.icono}</span>
                    ${p.es_reto_diario ? '<span class="etiqueta">Reto del Día</span>' : ""}
                </div>
                <h3 class="tarjeta-titulo">${escaparHtml(p.minijuego.nombre)}</h3>
                <p class="tarjeta-texto">${dia} · ${hora}</p>
                <p class="tarjeta-partida-puntos">${formatearNumero(p.puntuacion)} <span>puntos</span></p>
                <p class="tarjeta-pie">
                    <span class="texto-acierto">${p.aciertos} ${p.aciertos === 1 ? "acierto" : "aciertos"}</span> ·
                    <span class="texto-fallo">${p.fallos} ${p.fallos === 1 ? "fallo" : "fallos"}</span> ·
                    ${p.tiempo_empleado} s
                </p>
            </article>`;
    }).join("");
}
