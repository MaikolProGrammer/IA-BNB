(function () {
  const form = document.getElementById('searchForm');
  const depto = document.getElementById('departamentoId');
  const muni = document.getElementById('municipioId');

  // al cambiar de departamento se recarga para traer sus municipios.
  if (depto) {
    depto.addEventListener('change', function () {
      if (muni) muni.value = '';
      form.submit();
    });
  }

  // "Usar mi ubicación": rellena lat/lng ocultos; el radio se elige en el select y se aplica con el formulario.
  const btnUbicacion = document.getElementById('btnUbicacion');
  if (btnUbicacion) {
    btnUbicacion.addEventListener('click', function () {
      const estado = document.getElementById('ubicacionEstado');
      if (!navigator.geolocation) {
        estado.textContent = 'Tu navegador no permite geolocalización.';
        return;
      }
      estado.textContent = 'Obteniendo ubicación…';
      navigator.geolocation.getCurrentPosition(function (pos) {
        document.getElementById('lat').value = pos.coords.latitude.toFixed(6);
        document.getElementById('lng').value = pos.coords.longitude.toFixed(6);
        estado.textContent = 'Ubicación lista. Aplica los filtros para ver la distancia (el radio es opcional).';
      }, function () {
        estado.textContent = 'No pudimos obtener tu ubicación.';
      });
    });
  }
})();
