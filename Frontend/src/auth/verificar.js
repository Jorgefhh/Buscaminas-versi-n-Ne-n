// ============================================
// verificar.js
// Lógica de la pantalla de verificación de correo.
// Al cargar la página el backend ya envió el código,
// por eso NO se hace fetch al inicio; solamente se
// espera que el usuario ingrese el código y lo envíe.
// ============================================

// ---------- Reloj decorativo de la franja ----------
const cajaReloj = document.getElementById("reloj");
function actualizarReloj() {
  if (!cajaReloj) return;
  const ahora = new Date();
  const horas = String(ahora.getHours()).padStart(2, "0");
  const minutos = String(ahora.getMinutes()).padStart(2, "0");
  cajaReloj.textContent = `${horas}:${minutos}`;
}
actualizarReloj();
setInterval(actualizarReloj, 1000 * 30);

// ---------- Recuperar el correo del sessionStorage ----------
// Lo guardamos en auth.js justo antes de redirigir a esta página.
const correo = sessionStorage.getItem("correoVerificacion");

const correoDestino = document.getElementById("correo-destino");
if (correo) {
  correoDestino.textContent = correo;
} else {
  // Si alguien llega sin pasar por el registro, lo mandamos de vuelta
  window.location.href = "registrar.html";
}

// ---------- Referencias a elementos del DOM ----------
const inputCodigo       = document.getElementById("codigo");
const codigoWrapper     = document.getElementById("codigo-wrapper");
const btnContinuar      = document.getElementById("btn-continuar");
const mensajeError      = document.getElementById("mensaje-error");
const mensajeExito      = document.getElementById("mensaje-exito");
const btnReenviar       = document.getElementById("btn-reenviar");
const textoReenviar     = document.getElementById("texto-reenviar");
const cuentaRegresiva   = document.getElementById("cuenta-regresiva");

// ---------- Habilitar el botón de continuar según el input ----------
// Solo se activa cuando hay exactamente 6 dígitos numéricos.
inputCodigo.addEventListener("input", () => {
  // Filtramos caracteres no numéricos en tiempo real
  inputCodigo.value = inputCodigo.value.replace(/\D/g, "").slice(0, 6);

  const esValido = inputCodigo.value.length === 6;
  btnContinuar.disabled = !esValido;

  // Limpiar estado de error mientras el usuario escribe
  if (codigoWrapper.classList.contains("con-error")) {
    codigoWrapper.classList.remove("con-error");
    mensajeError.textContent = "";
  }
});

// ---------- Helpers visuales ----------
function mostrarError(texto) {
  codigoWrapper.classList.remove("con-exito");
  codigoWrapper.classList.add("con-error");
  mensajeError.textContent = texto;
  mensajeExito.textContent = "";
  inputCodigo.select(); // Selecciona el texto para que sea fácil corregirlo
}

function mostrarExito(texto) {
  codigoWrapper.classList.remove("con-error");
  codigoWrapper.classList.add("con-exito");
  mensajeExito.textContent = texto;
  mensajeError.textContent = "";
}

function setBtnCargando(cargando) {
  if (cargando) {
    btnContinuar.disabled = true;
    btnContinuar.innerHTML = `
      <span class="btn-cargando">
        <span class="spinner"></span>
        Verificando...
      </span>`;
  } else {
    btnContinuar.disabled = false;
    btnContinuar.textContent = "Continuar";
  }
}

// ---------- Envío del formulario ----------
const formVerificar = document.getElementById("form-verificar");

formVerificar.addEventListener("submit", async (evento) => {
  evento.preventDefault();

  const codigo = inputCodigo.value.trim();

  // Validación básica de formato antes de hacer el fetch
  if (codigo.length !== 6 || !/^\d{6}$/.test(codigo)) {
    mostrarError("El código debe tener exactamente 6 dígitos numéricos.");
    return;
  }

  setBtnCargando(true);

  try {
    const respuesta = await verificarCodigo({ correo, codigo });
    // El backend devuelve { token, nombreUsuarios, correo, exp }
    // igual que el login, así que reutilizamos la misma lógica de sesión.

    mostrarExito("¡Correo verificado! Entrando al juego...");

    // Guardamos la sesión
    localStorage.setItem("token", respuesta.token);
    localStorage.setItem("usuario", JSON.stringify(respuesta));

    // Limpiamos el correo temporal del sessionStorage
    sessionStorage.removeItem("correoVerificacion");

    // Redirigimos al menú principal después de un breve momento
    setTimeout(() => {
      window.location.href = "../inicio/menu.html";
    }, 1200);

  } catch (error) {
    setBtnCargando(false);
    mostrarError(error.message || "Código incorrecto. Revisá el correo e intentá de nuevo.");
  }
});

// ---------- Cuenta regresiva para el botón "Reenviar" ----------
// El usuario tiene que esperar 90 segundos antes de poder pedir un nuevo código.
const SEGUNDOS_ESPERA = 90;
let segundosRestantes = SEGUNDOS_ESPERA;
let intervaloReenvio = null;

function formatearTiempo(seg) {
  const m = Math.floor(seg / 60);
  const s = seg % 60;
  return `${m}:${String(s).padStart(2, "0")}`;
}

function iniciarCuentaRegresiva() {
  segundosRestantes = SEGUNDOS_ESPERA;
  btnReenviar.disabled = true;
  textoReenviar.innerHTML = `Reenviar en <span id="cuenta-regresiva">${formatearTiempo(segundosRestantes)}</span>`;

  if (intervaloReenvio) clearInterval(intervaloReenvio);

  intervaloReenvio = setInterval(() => {
    segundosRestantes--;
    const contadorEl = document.getElementById("cuenta-regresiva");
    if (contadorEl) contadorEl.textContent = formatearTiempo(segundosRestantes);

    if (segundosRestantes <= 0) {
      clearInterval(intervaloReenvio);
      btnReenviar.disabled = false;
      textoReenviar.textContent = "Reenviar código";
    }
  }, 1000);
}

// Arrancamos la cuenta al cargar la página
iniciarCuentaRegresiva();

// ---------- Click en "Reenviar código" ----------
btnReenviar.addEventListener("click", async () => {
  btnReenviar.disabled = true;
  textoReenviar.textContent = "Enviando...";
  mensajeError.textContent = "";
  mensajeExito.textContent = "";

  try {
    await reenviarCodigo({ correo });
    mostrarExito("Nuevo código enviado. Revisá tu correo.");
    // Reiniciamos la cuenta regresiva
    iniciarCuentaRegresiva();
  } catch (error) {
    // Si falla el reenvío, volvemos a habilitar el botón rápido
    btnReenviar.disabled = false;
    textoReenviar.textContent = "Reenviar código";
    mostrarError(error.message || "No se pudo reenviar el código. Intentá de nuevo.");
  }
});
