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
})();
