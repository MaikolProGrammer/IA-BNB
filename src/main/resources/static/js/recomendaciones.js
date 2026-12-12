(function () {
  const raiz = document.getElementById('recomendaciones');
  const form = document.getElementById('recomendaciones-form');
  if (!raiz || !form) return;

  const estado = document.getElementById('recomendaciones-estado');
  const lista = document.getElementById('recomendaciones-resultados');
  const aviso = document.getElementById('recomendaciones-aviso');
  const avisoTexto = document.getElementById('recomendaciones-aviso-texto');

  function numero(valor) {
    return valor === '' || valor == null ? null : Number(valor);
  }

  function leerPreferencias() {
    const datos = new FormData(form);
    const comodidades = datos.getAll('comodidadIds').map(Number);
    return {
      presupuestoMax: numero(datos.get('presupuestoMax')),
      huespedes: numero(datos.get('huespedes')),
      habitaciones: numero(datos.get('habitaciones')),
      departamentoId: numero(datos.get('departamentoId')),
      municipioId: null,
      tipoInmuebleId: numero(datos.get('tipoInmuebleId')),
      comodidadIds: comodidades.length ? comodidades : null
    };
  }

  function hayPreferencias(p) {
    return p.presupuestoMax != null || p.huespedes != null || p.habitaciones != null
      || p.departamentoId != null || p.tipoInmuebleId != null || p.comodidadIds != null;
  }

  function el(etiqueta, clases, texto) {
    const nodo = document.createElement(etiqueta);
    if (clases) nodo.className = clases;
    if (texto != null) nodo.textContent = texto;
    return nodo;
  }

  function tarjeta(r) {
    const p = r.publicacion;
    const li = el('li', 'bg-surface-container-lowest rounded-lg border border-outline-variant/40 overflow-hidden flex flex-col');

    const enlace = el('a', 'flex flex-col flex-1 hover:bg-surface-container-low transition-colors');
    enlace.href = raiz.dataset.detalle + encodeURIComponent(p.id);

    if (p.urlPortada) {
      const img = el('img', 'w-full h-36 object-cover');
      img.src = p.urlPortada;
      img.alt = '';
      img.loading = 'lazy';
      enlace.appendChild(img);
    }

    const cuerpo = el('div', 'p-space-md flex flex-col gap-space-sm flex-1');
    const cabecera = el('div', 'flex items-start justify-between gap-space-sm');
    cabecera.appendChild(el('h3', 'font-headline-sm text-headline-sm', p.titulo));
    cabecera.appendChild(el('span',
      'shrink-0 px-space-sm py-space-xs rounded-full bg-primary-container text-on-primary font-label-md text-label-md',
      r.puntaje + ' %'));
    cuerpo.appendChild(cabecera);

    const lugar = [p.municipio && p.municipio.nombre, p.municipio && p.municipio.departamento && p.municipio.departamento.nombre]
      .filter(Boolean).join(', ');
    cuerpo.appendChild(el('p', 'font-body-sm text-body-sm text-on-surface-variant', lugar));
    cuerpo.appendChild(el('p', 'font-label-lg text-label-lg',
      Number(p.precioPorNoche).toLocaleString('es-CO') + ' ' + p.moneda + ' / noche'));

    if (r.desglose && r.desglose.length) {
      const detalle = el('ul', 'flex flex-wrap gap-space-xs');
      r.desglose.forEach(function (d) {
        detalle.appendChild(el('li',
          'px-space-sm py-space-xs rounded-full bg-surface-container-low font-label-sm text-label-sm text-on-surface-variant',
          d.criterio + ' ' + d.cumplimiento + ' %'));
      });
      cuerpo.appendChild(detalle);
    }
    enlace.appendChild(cuerpo);
    li.appendChild(enlace);
    return li;
  }

  function avisar(texto, esError) {
    estado.textContent = texto;
    estado.classList.toggle('text-error', !!esError);
    estado.classList.toggle('text-on-surface-variant', !esError);
  }

  function mostrarAviso(texto) {
    avisoTexto.textContent = texto || '';
    aviso.hidden = !texto;
  }

  function limpiar() {
    lista.replaceChildren();
    mostrarAviso('');
    avisar('');
    document.dispatchEvent(new CustomEvent('aibnb:preferencias', { detail: null }));
  }

  form.addEventListener('submit', async function (ev) {
    ev.preventDefault();
    const preferencias = leerPreferencias();
    if (!hayPreferencias(preferencias)) {
      lista.replaceChildren();
      mostrarAviso('');
      avisar('Indica al menos una preferencia.', true);
      return;
    }

    avisar('Buscando coincidencias…');
    const cabeceras = { 'Content-Type': 'application/json' };
    cabeceras[raiz.dataset.csrfHeader] = raiz.dataset.csrfToken;
    try {
      const resp = await fetch(raiz.dataset.url, { method: 'POST', headers: cabeceras, body: JSON.stringify(preferencias) });
      let datos = null;
      try { datos = await resp.json(); } catch (e) { /* sin JSON */ }
      if (!resp.ok) {
        throw new Error((datos && datos.mensaje) || 'No se pudieron calcular las coincidencias.');
      }
      lista.replaceChildren(...datos.recomendaciones.map(tarjeta));
      if (datos.hayCoincidencias) {
        mostrarAviso('');
        avisar(datos.recomendaciones.length + ' alojamientos ordenados por coincidencia.');
      } else {
        // ningún inmueble alcanza el umbral: se avisa y se invita a ampliar o modificar la búsqueda
        mostrarAviso(datos.mensaje);
        avisar('');
      }
      // el asistente usa las mismas preferencias para ver primero lo que mejor encaja
      document.dispatchEvent(new CustomEvent('aibnb:preferencias', { detail: preferencias }));
    } catch (e) {
      lista.replaceChildren();
      mostrarAviso('');
      avisar(e instanceof TypeError ? 'No se pudo conectar con el servidor.' : e.message, true);
    }
  });

  document.getElementById('recomendaciones-limpiar').addEventListener('click', limpiar);

  // "Modificar": vuelve al primer campo del formulario para ajustar las preferencias
  document.getElementById('recomendaciones-modificar').addEventListener('click', function () {
    const primero = form.querySelector('input, select');
    form.scrollIntoView({ block: 'start', behavior: 'smooth' });
    if (primero) primero.focus({ preventScroll: true });
  });

  // "Ampliar": descarta las preferencias y lleva al catálogo completo que está debajo
  document.getElementById('recomendaciones-ver-todo').addEventListener('click', function () {
    form.reset();
    limpiar();
    const catalogo = document.getElementById('searchForm');
    if (catalogo) catalogo.scrollIntoView({ block: 'start', behavior: 'smooth' });
  });
})();
