(function () {
  const pass = document.getElementById('contrasena');
  const confirm = document.getElementById('confirmarContrasena');
  const bar = document.getElementById('strengthBar');
  const label = document.getElementById('strengthLabel');
  const rules = {
    len: document.getElementById('ruleLen'),
    num: document.getElementById('ruleNum'),
    sym: document.getElementById('ruleSym')
  };

  function paint(el, ok) {
    el.classList.toggle('text-primary', ok);
    el.classList.toggle('font-semibold', ok);
    el.querySelector('.material-symbols-outlined').textContent = ok ? 'check_circle' : 'radio_button_unchecked';
  }

  function evaluar() {
    const v = pass.value;
    const ok = { len: v.length >= 8, num: /\d/.test(v), sym: /[^A-Za-z0-9]/.test(v) };
    paint(rules.len, ok.len); paint(rules.num, ok.num); paint(rules.sym, ok.sym);
    const score = Object.values(ok).filter(Boolean).length;
    const niveles = [['0%', 'bg-error', '—'], ['33%', 'bg-error', 'Débil'], ['66%', 'bg-amber-500', 'Media'], ['100%', 'bg-primary-container', 'Fuerte']];
    bar.style.width = niveles[score][0];
    bar.className = 'h-full rounded-full transition-all ' + niveles[score][1];
    label.textContent = 'Nivel: ' + niveles[score][2];
  }

  function coincide() {
    if (!confirm.value) { confirm.setCustomValidity(''); return; }
    confirm.setCustomValidity(confirm.value === pass.value ? '' : 'Las contraseñas no coinciden.');
  }

  pass.addEventListener('input', function () { evaluar(); coincide(); });
  confirm.addEventListener('input', coincide);
  evaluar();

  // mostrar / ocultar contrasena (botones con data-toggle="idDelInput")
  document.querySelectorAll('[data-toggle]').forEach(function (btn) {
    btn.addEventListener('click', function () {
      const input = document.getElementById(btn.dataset.toggle);
      const show = input.type === 'password';
      input.type = show ? 'text' : 'password';
      btn.querySelector('.material-symbols-outlined').textContent = show ? 'visibility_off' : 'visibility';
      btn.setAttribute('aria-pressed', String(show));
    });
  });

  // evita doble envio
  const form = document.getElementById('registerForm');
  const submit = document.getElementById('submitBtn');
  form.addEventListener('submit', function () { submit.disabled = true; });
  window.addEventListener('pageshow', function () { submit.disabled = false; });
})();
