// Funciones comunes a todas las páginas de MiniMarket Amatista

// La sesión se guarda en el navegador (sessionStorage) mientras la pestaña esté abierta
const Sesion = {
    guardar(cliente) { sessionStorage.setItem('cliente', JSON.stringify(cliente)); },
    leer() {
        const texto = sessionStorage.getItem('cliente');
        return texto ? JSON.parse(texto) : null;
    },
    cerrar() { sessionStorage.removeItem('cliente'); }
};

// Llama a la API y devuelve { ok, estado, datos } sin lanzar errores
async function api(url, opciones) {
    const respuesta = await fetch(url, opciones);
    let datos = null;
    try { datos = await respuesta.json(); } catch (e) { /* respuesta sin cuerpo */ }
    return { ok: respuesta.ok, estado: respuesta.status, datos };
}

function enviarJson(metodo, cuerpo) {
    return { method: metodo, headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(cuerpo) };
}

function soles(numero) { return 'S/ ' + Number(numero).toFixed(2); }

function mostrar(elemento, texto) { elemento.textContent = texto; elemento.hidden = false; }
function ocultar(elemento) { elemento.hidden = true; }

// Páginas que exigen haber iniciado sesión
function exigirSesion() {
    const cliente = Sesion.leer();
    if (!cliente) { window.location.href = 'index.html'; return null; }
    document.getElementById('bienvenida').textContent = 'Bienvenido(a), ' + cliente.nombre;
    document.getElementById('btnSalir').addEventListener('click', () => {
        Sesion.cerrar();
        window.location.href = 'index.html';
    });
    return cliente;
}

// Barra superior con el logo (se repite en catálogo y compra)
function barraSuperior() {
    return `<header class="barra">
        <div class="marca"><img src="img/logo-icono.svg" alt="Logo"><span>Mini<b>Market</b> Amatista</span></div>
        <div class="espacio"></div>
        <span id="bienvenida"></span>
        <button id="btnSalir" type="button">Salir</button>
    </header>`;
}
