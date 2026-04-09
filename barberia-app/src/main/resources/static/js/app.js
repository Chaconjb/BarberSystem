/**
 * app.js — Router SPA y bootstrap de la aplicación.
 */
(function () {
  if (!Auth.requireAuth()) return;

  const user = Auth.getUser();
  document.getElementById('sidebarUser').textContent = user?.username || '';
  document.getElementById('topbarUser').textContent = (user?.role || '').replace('_', ' ');

  // Sidebar toggle (mobile)
  document.getElementById('sidebarToggle')?.addEventListener('click', () => {
    document.getElementById('sidebar').classList.toggle('show');
  });

  // Logout
  document.getElementById('logoutBtn').addEventListener('click', (e) => {
    e.preventDefault();
    Auth.logout();
    window.location.href = '/login.html';
  });

  // Router
  const pages = {
    dashboard:    { title: 'Dashboard',   render: DashboardPage.render },
    appointments: { title: 'Citas',       render: AppointmentsPage.render },
    clients:      { title: 'Clientes',    render: ClientsPage.render },
    employees:    { title: 'Empleados',   render: EmployeesPage.render },
    services:     { title: 'Servicios',   render: ServicesPage.render },
    reports:      { title: 'Reportes',    render: ReportsPage.render },
  };

  function navigate(page) {
    const p = pages[page] || pages.dashboard;
    document.getElementById('pageTitle').textContent = p.title;
    document.querySelectorAll('.sidebar .nav-link').forEach(l => {
      l.classList.toggle('active', l.dataset.page === page);
    });
    document.getElementById('pageContent').innerHTML = '<div class="text-center py-5"><div class="spinner-border text-warning"></div></div>';
    p.render(document.getElementById('pageContent'));
  }

  document.querySelectorAll('.sidebar .nav-link[data-page]').forEach(link => {
    link.addEventListener('click', (e) => {
      e.preventDefault();
      navigate(link.dataset.page);
    });
  });

  // Página inicial
  navigate('dashboard');
})();
