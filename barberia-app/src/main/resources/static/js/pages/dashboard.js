/**
 * Dashboard — Resumen del día.
 * Requisitos: 7.1, 7.2
 */
const DashboardPage = {
  async render(container) {
    container.innerHTML = `
      <div class="row g-3 mb-4" id="statsRow">
        ${[1,2,3,4].map(() => `
          <div class="col-6 col-md-3">
            <div class="card stat-card p-3 placeholder-glow">
              <span class="placeholder col-6 mb-2"></span>
              <span class="placeholder col-4"></span>
            </div>
          </div>`).join('')}
      </div>
      <div class="row g-3">
        <div class="col-12">
          <div class="card border-0 shadow-sm">
            <div class="card-header bg-white fw-bold">Citas de hoy</div>
            <div class="card-body p-0">
              <div class="table-responsive">
                <table class="table table-hover mb-0" id="todayTable">
                  <thead class="table-light">
                    <tr><th>Hora</th><th>Cliente</th><th>Barbero</th><th>Servicio</th><th>Estado</th><th>Acciones</th></tr>
                  </thead>
                  <tbody id="todayBody"><tr><td colspan="6" class="text-center py-3">Cargando...</td></tr></tbody>
                </table>
              </div>
            </div>
          </div>
        </div>
      </div>`;

    try {
      const today = new Date().toISOString().split('T')[0];
      const [summary, appointments] = await Promise.all([
        Api.get('/reports/daily'),
        Api.get('/appointments?date=' + today)
      ]);

      const stats = [
        { label: 'Citas hoy',     value: summary.totalAppointments,   icon: 'bi-calendar-check', color: 'bg-primary bg-opacity-10 text-primary' },
        { label: 'Completadas',   value: summary.completedAppointments, icon: 'bi-check-circle',  color: 'bg-success bg-opacity-10 text-success' },
        { label: 'Canceladas',    value: summary.cancelledAppointments, icon: 'bi-x-circle',      color: 'bg-danger bg-opacity-10 text-danger' },
        { label: 'Ingresos',      value: '$' + (summary.totalRevenue || 0).toFixed(2), icon: 'bi-cash-stack', color: 'bg-warning bg-opacity-10 text-warning' },
      ];

      document.getElementById('statsRow').innerHTML = stats.map(s => `
        <div class="col-6 col-md-3">
          <div class="card stat-card border-0 shadow-sm p-3">
            <div class="d-flex align-items-center gap-3">
              <div class="icon-box ${s.color}"><i class="bi ${s.icon}"></i></div>
              <div>
                <div class="fw-bold fs-5">${s.value}</div>
                <div class="text-muted small">${s.label}</div>
              </div>
            </div>
          </div>
        </div>`).join('');

      const tbody = document.getElementById('todayBody');
      if (!appointments.length) {
        tbody.innerHTML = '<tr><td colspan="6" class="text-center text-muted py-3">No hay citas para hoy</td></tr>';
        return;
      }
      tbody.innerHTML = appointments.map(a => `
        <tr>
          <td>${a.startTime?.substring(0,5) || ''}</td>
          <td>${a.clientId}</td>
          <td>${a.barberId}</td>
          <td>${a.serviceId}</td>
          <td><span class="badge badge-${a.status}">${a.status}</span></td>
          <td>
            ${a.status === 'SCHEDULED' || a.status === 'CONFIRMED' ? `
              <button class="btn btn-sm btn-success me-1" onclick="DashboardPage.complete(${a.id})">✓</button>
              <button class="btn btn-sm btn-secondary" onclick="DashboardPage.noShow(${a.id})">NS</button>
            ` : '—'}
          </td>
        </tr>`).join('');
    } catch (err) {
      container.innerHTML = `<div class="alert alert-danger">${err.message}</div>`;
    }
  },

  async complete(id) {
    try {
      await Api.patch(`/appointments/${id}/complete`);
      DashboardPage.render(document.getElementById('pageContent'));
    } catch (e) { alert(e.message); }
  },

  async noShow(id) {
    try {
      await Api.patch(`/appointments/${id}/no-show`);
      DashboardPage.render(document.getElementById('pageContent'));
    } catch (e) { alert(e.message); }
  }
};
