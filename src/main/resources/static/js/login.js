(function () {
  const form = document.getElementById('loginForm');
  const submitBtn = document.getElementById('submitBtn');
  const passwordInput = document.getElementById('password');
  const toggleBtn = document.getElementById('togglePasswordBtn');
  const toggleIcon = document.getElementById('passwordToggleIcon');

  // Mostrar / ocultar contraseña
  if (toggleBtn && passwordInput && toggleIcon) {
    toggleBtn.addEventListener('click', function () {
      const show = passwordInput.type === 'password';
      passwordInput.type = show ? 'text' : 'password';
      toggleIcon.textContent = show ? 'visibility_off' : 'visibility';
      toggleBtn.setAttribute('aria-pressed', String(show));
    });
  }

  // Estado de carga: el formulario SÍ se envía al servidor (POST /login).
  // Solo evitamos doble clic mientras se espera la respuesta.
  if (form && submitBtn) {
    const originalContent = submitBtn.innerHTML;

    form.addEventListener('submit', function () {
      submitBtn.disabled = true;
      submitBtn.innerHTML =
        '<svg class="animate-spin h-4 w-4" fill="none" viewBox="0 0 24 24" aria-hidden="true">' +
        '<circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>' +
        '<path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v8H4z"></path></svg>' +
        '<span>Iniciando sesión…</span>';
    });

    // Si el usuario vuelve con "atrás", restaura el botón.
    window.addEventListener('pageshow', function () {
      submitBtn.disabled = false;
      submitBtn.innerHTML = originalContent;
    });
  }
})();
