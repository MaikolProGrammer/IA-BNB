(function () {
  const raiz = document.getElementById('asistente');
  if (!raiz) return;

  const panel = document.getElementById('asistente-panel');
  const abrir = document.getElementById('asistente-toggle');
  const cerrar = document.getElementById('asistente-cerrar');
  const nuevo = document.getElementById('asistente-nuevo');
  const mensajes = document.getElementById('asistente-mensajes');
  const sugerencias = document.getElementById('asistente-sugerencias');
  const form = document.getElementById('asistente-form');
  const entrada = document.getElementById('asistente-entrada');
  const enviar = document.getElementById('asistente-enviar');
  const contexto = document.getElementById('asistente-contexto');
  const contador = document.getElementById('asistente-contador');
  const avisoLimite = document.getElementById('asistente-limite');

  const publicacionId = raiz.dataset.publicacionId ? Number(raiz.dataset.publicacionId) : null;
  const CLAVE = 'aibnb.asistente.' + (publicacionId || 'general');
  const MAX_GUARDADOS = 40;
  const TEXTO_CONTEXTO = publicacionId ? 'Preguntas sobre este inmueble' : 'Pregúntame por los inmuebles publicados';
  const SUGERENCIAS = publicacionId
    ? ['Resume este inmueble', '¿Qué comodidades tiene?', '¿Es buena opción para 4 personas?']
    : ['Cabañas para 4 personas', '¿Cuál es el más económico?', 'Compara los inmuebles de Bogotá', 'Muéstrame opciones con fotos'];
  const SALUDO = publicacionId
    ? 'Hola, soy el asistente de **AI-BNB**. Pregúntame lo que quieras saber de este inmueble.'
    : 'Hola, soy el asistente de **AI-BNB**. Cuéntame qué buscas (presupuesto, personas, ciudad, comodidades) y te ayudo a encontrarlo.';

  let conversacion = [];    // [{rol: 'USUARIO'|'ASISTENTE', contenido}] solo turnos respondidos bien
  let preferencias = null;  // las publica recomendaciones.js
  let ocupado = false;
  let visible = false;

  // ---------- Markdown seguro ----------
  const ETIQUETAS = ['p', 'br', 'strong', 'em', 'del', 'ul', 'ol', 'li', 'a', 'img', 'code', 'pre', 'blockquote',
    'h1', 'h2', 'h3', 'h4', 'table', 'thead', 'tbody', 'tr', 'th', 'td', 'hr'];
  const ENLACE_INTERNO = /^\/publicaciones\/\d+$/;
  const IMAGEN_HTTPS = /^https:\/\//i;

  if (window.DOMPurify) {
    // Defensa en profundidad: el servidor ya filtra, pero aquí solo se permiten enlaces a publicaciones
    // propias e imágenes https; cualquier otro href/src se elimina.
    window.DOMPurify.addHook('afterSanitizeAttributes', function (nodo) {
      if (nodo.tagName === 'A') {
        if (!ENLACE_INTERNO.test(nodo.getAttribute('href') || '')) nodo.removeAttribute('href');
      } else if (nodo.tagName === 'IMG') {
        if (!IMAGEN_HTTPS.test(nodo.getAttribute('src') || '')) {
          nodo.remove();
          return;
        }
        nodo.setAttribute('loading', 'lazy');
        nodo.setAttribute('referrerpolicy', 'no-referrer');
        nodo.setAttribute('decoding', 'async');
      }
    });
  }

  function aFragmento(markdown) {
    if (!window.marked || !window.DOMPurify) {
      const f = document.createDocumentFragment();
      f.appendChild(document.createTextNode(markdown)); // sin librerías: texto plano
      return f;
    }
    const html = window.marked.parse(markdown, { gfm: true, breaks: true, async: false });
    return window.DOMPurify.sanitize(html, {
      ALLOWED_TAGS: ETIQUETAS,
      ALLOWED_ATTR: ['href', 'src', 'alt', 'title'],
      ALLOWED_URI_REGEXP: /^(?:\/publicaciones\/\d+$|https:\/\/)/i,
      RETURN_DOM_FRAGMENT: true
    });
  }

  // ---------- Burbujas ----------
  const BASE = 'px-space-md py-space-sm rounded-xl font-body-md text-body-md break-words ';
  const ESTILOS = {
    usuario: BASE + 'max-w-[85%] self-end bg-primary-container text-on-primary whitespace-pre-wrap',
    asistente: BASE + 'max-w-[92%] self-start bg-surface-container-lowest border border-outline-variant/40 text-on-surface md-contenido',
    error: BASE + 'max-w-[92%] self-start bg-error-container text-on-error-container whitespace-pre-wrap',
    espera: BASE + 'self-start bg-surface-container-lowest border border-outline-variant/40'
  };

  function bajar() {
    mensajes.scrollTop = mensajes.scrollHeight;
  }

  function burbuja(tipo, texto) {
    const el = document.createElement('div');
    el.className = ESTILOS[tipo];
    if (tipo === 'asistente') {
      el.appendChild(aFragmento(texto));
      el.querySelectorAll('table').forEach(function (tabla) {
        const envoltura = document.createElement('div');
        envoltura.className = 'md-tabla';
        tabla.replaceWith(envoltura);
        envoltura.appendChild(tabla);
      });
      el.querySelectorAll('img').forEach(function (img) {
        // si la foto no carga se deja su descripción en lugar de un icono roto
        img.addEventListener('error', function () {
          img.replaceWith(document.createTextNode(img.alt ? '[' + img.alt + ']' : ''));
        }, { once: true });
        img.addEventListener('load', bajar, { once: true });
      });
    } else if (tipo === 'espera') {
      el.setAttribute('aria-label', 'El asistente está escribiendo');
      el.innerHTML = '<span class="asistente-puntos" aria-hidden="true"><span></span><span></span><span></span></span>';
    } else {
      el.textContent = texto;
      if (tipo === 'error') el.setAttribute('role', 'alert');
    }
    mensajes.appendChild(el);
    bajar();
    return el;
  }

  // ---------- Estado persistente (por pestaña) ----------
  function guardar() {
    try {
      sessionStorage.setItem(CLAVE, JSON.stringify({
        abierto: visible,
        conversacion: conversacion.slice(-MAX_GUARDADOS)
      }));
    } catch (e) { /* almacenamiento no disponible: la conversación sigue funcionando en memoria */ }
  }

  function leer() {
    try {
      const datos = JSON.parse(sessionStorage.getItem(CLAVE) || 'null');
      if (!datos) return null;
      const valida = Array.isArray(datos.conversacion) ? datos.conversacion.filter(function (m) {
        return m && (m.rol === 'USUARIO' || m.rol === 'ASISTENTE') && typeof m.contenido === 'string';
      }) : [];
      return { abierto: !!datos.abierto, conversacion: valida };
    } catch (e) {
      return null;
    }
  }

  // ---------- Sheet ----------
  function mostrar(abierto, conAnimacion) {
    visible = abierto;
    if (conAnimacion === false) panel.classList.add('transition-none');
    panel.classList.toggle('translate-x-full', !abierto);
    panel.inert = !abierto;
    abrir.classList.toggle('hidden', abierto); // clase y no [hidden]: .flex del botón pisaría el atributo
    abrir.setAttribute('aria-expanded', String(abierto));
    if (conAnimacion === false) {
      void panel.offsetWidth; // aplica el estado sin transición
      panel.classList.remove('transition-none');
    } else if (abierto) {
      entrada.focus({ preventScroll: true });
    } else {
      abrir.focus({ preventScroll: true });
    }
    if (abierto) bajar();
    guardar();
  }

  function actualizarContexto() {
    contexto.textContent = preferencias ? 'Usando tus preferencias de búsqueda' : TEXTO_CONTEXTO;
  }

  function pintarSugerencias() {
    sugerencias.replaceChildren();
    if (conversacion.length > 0) return;
    SUGERENCIAS.forEach(function (texto) {
      const chip = document.createElement('button');
      chip.type = 'button';
      chip.textContent = texto;
      chip.className = 'px-space-md py-space-xs rounded-full border border-outline-variant/60 bg-surface-container-lowest font-label-md text-label-md text-on-surface hover:bg-surface-container-low transition-colors';
      chip.addEventListener('click', function () { preguntar(texto); });
      sugerencias.appendChild(chip);
    });
  }

  function pintarConversacion() {
    mensajes.replaceChildren();
    burbuja('asistente', SALUDO);
    conversacion.forEach(function (m) {
      burbuja(m.rol === 'USUARIO' ? 'usuario' : 'asistente', m.contenido);
    });
    pintarSugerencias();
  }

  // ---------- Envío ----------
  async function mandar(texto) {
    const cuerpo = { mensaje: texto, historial: conversacion.slice(-10) };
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

  async function preguntar(texto) {
    texto = texto.trim();
    if (!texto || ocupado) return;

    ocupado = true;
    enviar.disabled = true;
    nuevo.disabled = true;
    entrada.value = '';
    ajustarAltura();
    sugerencias.replaceChildren();
    burbuja('usuario', texto);
    const espera = burbuja('espera');
    try {
      const respuesta = await mandar(texto);
      conversacion.push({ rol: 'USUARIO', contenido: texto }, { rol: 'ASISTENTE', contenido: respuesta });
      guardar();
      espera.remove();
      burbuja('asistente', respuesta);
    } catch (e) {
      espera.remove();
      burbuja('error', e.message);
      if (!entrada.value) entrada.value = texto; // para reintentar sin volver a escribirlo
      ajustarAltura();
    } finally {
      ocupado = false;
      enviar.disabled = false;
      nuevo.disabled = false;
      entrada.focus({ preventScroll: true });
    }
  }

  // Contador de caracteres: neutro, en alerta desde el 90 % y en rojo al llegar al máximo
  const CLASES_ALERTA = ['text-error', 'font-semibold'];
  const CLASES_LIMITE = ['border-error', 'focus:ring-error'];
  let estadoContador = 'normal';

  function actualizarContador() {
    const max = entrada.maxLength;
    const largo = entrada.value.length;
    const estado = largo >= max ? 'limite' : largo >= max * 0.9 ? 'alerta' : 'normal';

    contador.textContent = largo + ' / ' + max;
    contador.classList.toggle('text-on-surface-variant', estado === 'normal');
    CLASES_ALERTA.forEach(function (c) { contador.classList.toggle(c, estado !== 'normal'); });
    CLASES_LIMITE.forEach(function (c) { entrada.classList.toggle(c, estado === 'limite'); });

    if (estado !== estadoContador) {
      estadoContador = estado;
      avisoLimite.textContent = estado === 'limite' ? 'Alcanzaste el límite de ' + max + ' caracteres.'
        : estado === 'alerta' ? 'Te quedan ' + (max - largo) + ' caracteres.' : '';
    }
  }

  function ajustarAltura() {
    entrada.style.height = 'auto';
    entrada.style.height = Math.min(entrada.scrollHeight, 128) + 'px';
    actualizarContador();
  }

  // ---------- Eventos ----------
  form.addEventListener('submit', function (ev) {
    ev.preventDefault();
    preguntar(entrada.value);
  });

  entrada.addEventListener('input', ajustarAltura);
  entrada.addEventListener('keydown', function (ev) {
    if (ev.key === 'Enter' && !ev.shiftKey && !ev.isComposing) {
      ev.preventDefault();
      form.requestSubmit();
    }
  });

  abrir.addEventListener('click', function () { mostrar(true); });
  cerrar.addEventListener('click', function () { mostrar(false); });
  nuevo.addEventListener('click', function () {
    conversacion = [];
    guardar();
    pintarConversacion();
    entrada.focus({ preventScroll: true });
  });
  document.addEventListener('keydown', function (ev) {
    if (ev.key === 'Escape' && visible) mostrar(false);
  });

  // recomendaciones.js avisa cuando el usuario fija o limpia sus preferencias
  document.addEventListener('aibnb:preferencias', function (ev) {
    preferencias = ev.detail || null;
    actualizarContexto();
  });

  // ---------- Arranque ----------
  const previo = leer();
  if (previo) conversacion = previo.conversacion;
  actualizarContexto();
  pintarConversacion();
  mostrar(previo ? previo.abierto : false, false);
})();
