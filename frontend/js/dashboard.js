let _sidebarDelegationReady = false;
let _dashboardEventsReady = false;

function tienePermisoDeModulo(permisoClave) {
  if (typeof Utils.tienePermisoDeModulo === 'function') {
    return Utils.tienePermisoDeModulo(permisoClave);
  }
  return Utils.hasPermiso(permisoClave);
}

function tienePermisoDeItem(link) {
  const permiso = link.getAttribute('data-permiso');
  if (!permiso) return true;
  if (link.getAttribute('data-permiso-exact') === 'true') {
    return Utils.hasPermiso(permiso);
  }
  return tienePermisoDeModulo(permiso);
}

function initSidebarDelegation() {
  if (_sidebarDelegationReady) return;
  _sidebarDelegationReady = true;

  document.addEventListener('click', (e) => {
    const toggle = e.target.closest('.sidebar-sub-toggle');
    if (toggle) {
      e.preventDefault();
      const targetId = toggle.dataset.target;
      const submenu = document.getElementById(targetId);
      if (submenu) {
        const isOpening = !submenu.classList.contains('open');
        document.querySelectorAll('.sidebar-submenu.open').forEach(sm => {
          sm.classList.remove('open');
          const prevToggle = document.querySelector('.sidebar-sub-toggle[aria-controls="' + sm.id + '"]');
          if (prevToggle) prevToggle.classList.remove('open');
          const prevToggleByTarget = document.querySelector('.sidebar-sub-toggle[data-target="' + sm.id + '"]');
          if (prevToggleByTarget) prevToggleByTarget.classList.remove('open');
        });
        document.querySelectorAll('.sidebar-sub-toggle.open').forEach(t => {
          if (t !== toggle) t.classList.remove('open');
        });
        if (isOpening) {
          submenu.classList.add('open');
          toggle.classList.add('open');
        }
      }
      return;
    }

    const link = e.target.closest('[data-view]');
    if (link) {
      e.preventDefault();

      const permiso = link.getAttribute('data-permiso');
      if (permiso && !tienePermisoDeItem(link)) {
        Utils.showToast('No tienes permiso para este módulo', 'warning');
        return;
      }

      const ruta = link.getAttribute('data-view');
      const modulo = link.getAttribute('data-module');

      Utils.cargarVista(ruta, modulo);

      document.querySelectorAll('.sidebar-item').forEach((l) => l.classList.remove('active'));
      link.classList.add('active');

      const sidebar = document.getElementById('sidebar');
      const overlay = document.getElementById('sidebarOverlay');
      if (window.innerWidth < 992 && sidebar) {
        sidebar.classList.remove('sidebar-open');
        if (overlay) overlay.classList.remove('active');
      }
    }
  });
}

const Dashboard = {
  init() {
    const session = API.getSession() || {};
    const username = session.nombre || session.usuario || 'Usuario';
    const displayName = document.getElementById('display-name');
    if (displayName) displayName.textContent = username;

    const avatar = document.getElementById('topbar-avatar');
    if (avatar) avatar.textContent = (session.usuario || 'U').charAt(0).toUpperCase();

    const versionEl = document.getElementById('sidebar-version');
    if (versionEl && typeof PAYLOAD_VERSION !== 'undefined') versionEl.textContent = 'v' + PAYLOAD_VERSION;

    this.filtrarSidebar();
    this.bindEvents();
    this.initTheme();
    this.checkListaNegra();
  },

  initTheme() {
    const key = 'demo-theme';
    const apply = theme => {
      document.documentElement.dataset.theme = theme;
      const button = document.getElementById('btn-theme-toggle');
      if (button) button.innerHTML = theme === 'dark' ? '<i class="fas fa-sun"></i>' : '<i class="fas fa-moon"></i>';
    };
    const saved = localStorage.getItem(key);
    apply(saved === 'dark' ? 'dark' : 'light');
    const button = document.getElementById('btn-theme-toggle');
    if (button && !button.dataset.bound) {
      button.dataset.bound = 'true';
      button.addEventListener('click', () => {
        const next = document.documentElement.dataset.theme === 'dark' ? 'light' : 'dark';
        localStorage.setItem(key, next);
        apply(next);
      });
    }
  },

  filtrarSidebar() {
    const links = document.querySelectorAll('.sidebar-item[data-permiso]');
    links.forEach(link => {
      const permiso = link.dataset.permiso;
      const li = link.closest('li');
      if (!li) return;
      if (permiso && !tienePermisoDeItem(link)) {
        li.style.display = 'none';
      } else {
        li.style.display = '';
      }
    });

    document.querySelectorAll('ul.sidebar-submenu').forEach(sub => {
      const hasVisible = Array.from(sub.children).some(li => li.style.display !== 'none');
      const toggle = document.querySelector('[data-target="' + sub.id + '"]');
      const parentLi = toggle ? toggle.closest('li') : null;
      if (parentLi) parentLi.style.display = hasVisible ? '' : 'none';
    });
  },

  async checkListaNegra() {
    try {
      const lista = await API.get('/clientes/lista-negra');
      if (lista && lista.length > 0) {
        Utils.showToast(lista.length + ' cliente(s) en lista negra', 'warning');
        const welcome = document.querySelector('.welcome-container .welcome-card');
        if (welcome) {
          const alert = document.createElement('div');
          alert.className = 'alert alert-warning d-flex align-items-center justify-content-between mb-3';
          alert.style.maxWidth = '420px';
          alert.style.margin = '0 auto 16px auto';
          alert.innerHTML =
            '<div><i class="fas fa-ban me-2"></i><strong>' + lista.length + '</strong> cliente(s) en lista negra</div>' +
            '<a href="#" class="btn btn-sm btn-outline-danger" onclick="event.preventDefault();document.querySelector(\'[data-view=&quot;pages/clientes.html&quot;][data-module=&quot;clientes&quot;]\').click();">Ver</a>';
          welcome.prepend(alert);
        }
      }
    } catch (_) {}
  },

  bindEvents() {
    if (_dashboardEventsReady) return;
    _dashboardEventsReady = true;

    const logoutBtn = document.getElementById('btn-logout');
    if (logoutBtn) {
      logoutBtn.addEventListener('click', () => Auth.logout());
    }

    const reloadBtn = document.getElementById('btn-reload');
    if (reloadBtn) {
      reloadBtn.addEventListener('click', () => Utils.recargarModulo());
    }

    const sidebarToggle = document.getElementById('sidebarToggle');
    const sidebar = document.getElementById('sidebar');
    const overlay = document.getElementById('sidebarOverlay');

    if (sidebarToggle && sidebar) {
      sidebarToggle.addEventListener('click', (e) => {
        e.stopPropagation();
        sidebar.classList.toggle('sidebar-open');
        if (overlay) overlay.classList.toggle('active');
      });

      if (overlay) {
        overlay.addEventListener('click', () => {
          sidebar.classList.remove('sidebar-open');
          overlay.classList.remove('active');
        });
      }

      document.addEventListener('click', (e) => {
        if (window.innerWidth < 992 &&
            sidebar.classList.contains('sidebar-open') &&
            !sidebar.contains(e.target) &&
            !sidebarToggle.contains(e.target)) {
          sidebar.classList.remove('sidebar-open');
          if (overlay) overlay.classList.remove('active');
        }
      });
    }
  },
};

// Salvaguarda global: esta app es de una sola página y nunca usa el envío nativo de formularios.
// Si un formulario se envía (p. ej. al presionar Enter en un campo) y su módulo no lo manejó,
// se evita la recarga de la página y Enter equivale al botón principal del modal.
document.addEventListener('submit', event => {
  if (event.defaultPrevented) return;
  const form = event.target;
  if (!(form instanceof HTMLFormElement)) return;
  event.preventDefault();
  const modal = form.closest('.modal');
  if (!modal) return;
  const botones = Array.from(modal.querySelectorAll('.modal-footer button'))
    .filter(b => !b.hasAttribute('data-bs-dismiss') && !b.disabled && b.offsetParent !== null);
  const principal = botones[botones.length - 1];
  if (principal) principal.click();
});
