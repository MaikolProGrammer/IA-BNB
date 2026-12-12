(function () {
  const raiz = document.getElementById('asistente');
  if (!raiz) return;

  const panel = document.getElementById('asistente-panel');
  const abrir = document.getElementById('asistente-toggle');
  const cerrar = document.getElementById('asistente-cerrar');
  const mensajes = document.getElementById('asistente-mensajes');
  const form = document.getElementById('asistente-form');
  const entrada = document.getElementById('asistente-entrada');
  const enviar = document.getElementById('asistente-enviar');
  const contexto = document.getElementById('asistente-contexto');

  const publicacionId = raiz.dataset.publicacionId ? Number(raiz.dataset.publicacionId) : null;
  const TEXTO_CONTEXTO = publicacionId
    ? 'Preguntas sobre este inmueble'
    : 'Pregúntame por los inmuebles publicados';

  let historial = [];       // solo turnos que el servidor respondió bien
  let preferencias = null;  // las publica recomendaciones.js
  let ocupado = false;

  const BASE = 'max-w-[85%] px-space-md py-space-sm rounded-lg font-body-md text-body-md whitespace-pre-wrap break-words ';
  const ESTILOS = {
    usuario: BASE + 'self-end bg-primary-container text-on-primary',
    asistente: BASE + 'self-start bg-surface-container-low text-on-surface',
    error: BASE + 'self-start bg-error-container text-on-error-container',
    espera: BASE + 'self-start bg-surface-container-low text-on-surface-variant italic'
  };

  function burbuja(tipo, texto) {
    const el = document.createElement('div');
    el.className = ESTILOS[tipo];
    el.textContent = texto; // textContent: la respuesta del modelo nunca se interpreta como HTML
    if (tipo === 'error') el.setAttribute('role', 'alert');
    mensajes.appendChild(el);
    mensajes.scrollTop = mensajes.scrollHeight;
    return el;
  }

  function mostrarPanel(visible) {
    panel.hidden = !visible;
    panel.classList.toggle('hidden', !visible);
    panel.classList.toggle('flex', visible);
    abrir.setAttribute('aria-expanded', String(visible));
    if (visible) entrada.focus(); else abrir.focus();
  }

  function actualizarContexto() {
    contexto.textContent = preferencias ? 'Usando tus preferencias de búsqueda' : TEXTO_CONTEXTO;
  }

  async function mandar(texto) {
    const cuerpo = { mensaje: texto, historial: historial.slice(-10) };
    if (preferencias) cuerpo.preferencias = preferencias;
    if (publicacionId) cuerpo.publicacionId = publicacionId;

    const cabeceras = { 'Content-Type': 'application/json' };
    cabeceras[raiz.dataset.csrfHeader] = raiz.dataset.csrfToken;

    let resp;
    try {
      resp = await fetch(raiz.dataset.url, { method: 'POST', headers: cabeceras, body: JSON.stringify(cuerpo) });
    } catch (e) {
      throw new Error('No se pudo conectar con el servidor. Revisa tu conexión e inténtalo de nuevo.');
    }
    let datos = null;
    try { datos = await resp.json(); } catch (e) { /* respuesta sin JSON */ }
    if (!resp.ok) {
      throw new Error((datos && datos.mensaje) || 'El asistente no pudo responder (error ' + resp.status + ').');
    }
    return datos.respuesta;
  }

  form.addEventListener('submit', async function (ev) {
    ev.preventDefault();
    const texto = entrada.value.trim();
    if (!texto || ocupado) return;

    ocupado = true;
    enviar.disabled = true;
    entrada.value = '';
    burbuja('usuario', texto);
    const espera = burbuja('espera', 'Escribiendo…');
    try {
      const respuesta = await mandar(texto);
      historial.push({ rol: 'USUARIO', contenido: texto }, { rol: 'ASISTENTE', contenido: respuesta });
      espera.remove();
      burbuja('asistente', respuesta);
    } catch (e) {
      espera.remove();
      burbuja('error', e.message);
    } finally {
      ocupado = false;
      enviar.disabled = false;
      entrada.focus();
    }
  });

  // Enter envía; Shift+Enter hace salto de línea
  entrada.addEventListener('keydown', function (ev) {
    if (ev.key === 'Enter' && !ev.shiftKey) {
      ev.preventDefault();
      form.requestSubmit();
    }
  });

  abrir.addEventListener('click', function () { mostrarPanel(panel.hidden); });
  cerrar.addEventListener('click', function () { mostrarPanel(false); });
  document.addEventListener('keydown', function (ev) {
    if (ev.key === 'Escape' && !panel.hidden) mostrarPanel(false);
  });

  // recomendaciones.js avisa cuando el usuario fija o limpia sus preferencias
  document.addEventListener('aibnb:preferencias', function (ev) {
    preferencias = ev.detail || null;
    actualizarContexto();
  });

  burbuja('asistente', publicacionId
    ? 'Hola, soy el asistente de AI-BNB. Pregúntame lo que quieras saber de este inmueble.'
    : 'Hola, soy el asistente de AI-BNB. Cuéntame qué buscas (presupuesto, personas, ciudad, comodidades) y te ayudo a encontrarlo.');
  actualizarContexto();
})();
