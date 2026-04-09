/**
 * Reports — Reportes y estadísticas con Chart.js.
 * Requisitos: 7.3, 7.4, 7.5, 7.6
 */
const ReportsPage = {
  revenueChart: null,

  async render(container) {
    const now = new Date();
    const year = now.getFullYear();
    const month = now.getMonth() + 1;

    container.innerHTML = `
      <div class="d-flex justify-content-between align-items-center mb-3">
        <h5 class="mb-0">Reportes</h5>
        <div class="d-flex gap-2">
          <select class="form-select form-select-sm" id="reportYear" style="width:100px">
            ${[year-1, year, year+1].map(y => `<option value="${y}" ${y===year?'selected':''}>${y}</option>`).join('')}
          </select>
          <select class="form-select form-select-sm" id="reportMonth" style="width:130px">
            ${['Enero','Febrero','Marzo','Abril','Mayo','Junio','Julio','Agosto','Septiembre','Octubre','Noviembre','Diciembre']
              .map((m,i) => `<option value="${i+1}" ${i+1===month?'selected':''}>${m}</option>`).join('')}
          </select>
          <button class="btn btn-warning btn-sm fw-bold" onclick="ReportsPage.load()">
            <i class="bi bi-arrow-clockwise me-1"></i>Actualizar
          </button>
        </div>
      </div>

      <div class="row g-3 mb-4" id="reportStats">
        <div class="col-12 text-center py-3"><div class="spinner-border text-warning"></div></div>
      </div>

      <div class="row g-3">
        <div class="col-md-8">
          <div class="card border-0 shadow-sm">
            <div class="card-header bg-white fw-bold">Ingresos por Día</div>
            <div class="card-body">
              <canvas id="revenueChart" height="100"></canvas>
            </div>
          </div>
        </div>
        <div class="col-md-4">
          <div class="card border-0 shadow-sm h-100">
            <div class="card-header bg-white fw-bold">Servicios Populares</div>
            <div class="card-body p-0">
              <ul class="list-group list-group-flush" id="popularList">
                <li class="list-group-item text-center text-muted">Cargando...</li>
              </ul>
            </div>
          </div>
        </div>
      </div>`;

    await this.load();
  },

  async load() {
    const year  = +document.getElementById('reportYear').value;
    const month = +document.getElementById('reportMonth').value;

    try {
      const [monthly, popular] = await Promise.all([
        Api.get(`/reports/monthly?year=${year}&month=${month}`),
        Api.get(`/reports/popular-services`)
      ]);

      // Stats cards
      document.getElementById('reportStats').innerHTML = [
        { label: 'Ingresos Totales', value: '$' + (monthly.totalRevenue || 0).toFixed(2), icon: 'bi-cash-stack', color: 'bg-success' },
        { label: 'Total Citas',      value: monthly.totalAppointments,                     icon: 'bi-calendar-check', color: 'bg-primary' },
        { label: 'Clientes Nuevos',  value: monthly.newClients,                            icon: 'bi-person-plus', color: 'bg-info' },
        { label: 'Ticket Promedio',  value: '$' + (monthly.averageTicket || 0).toFixed(2), icon: 'bi-receipt', color: 'bg-warning' },
      ].map(s => `
        <div class="col-6 col-md-3">
          <div class="card stat-card border-0 shadow-sm p-3">
            <div class="d-flex align-items-center gap-3">
              <div class="icon-box ${s.color} bg-opacity-10 text-${s.color.replace('bg-','')}">
                <i class="bi ${s.icon}"></i>
              </div>
              <div>
                <div class="fw-bold fs-5">${s.value}</div>
                <div class="text-muted small">${s.label}</div>
              </div>
            </div>
          </div>
        </div>`).join('');

      // Revenue chart
      const labels  = (monthly.revenueByDay || []).map(d => d.date?.substring(5));
      const values  = (monthly.revenueByDay || []).map(d => d.revenue);

      if (this.revenueChart) this.revenueChart.destroy();
      const ctx = document.getElementById('revenueChart');
      if (ctx) {
        this.revenueChart = new Chart(ctx, {
          type: 'bar',
          data: {
            labels,
            datasets: [{
              label: 'Ingresos ($)',
              data: values,
              backgroundColor: 'rgba(255,193,7,0.7)',
              borderColor: '#ffc107',
              borderWidth: 1,
              borderRadius: 4,
            }]
          },
          options: {
            responsive: true,
            plugins: { legend: { display: false } },
            scales: { y: { beginAtZero: true } }
          }
        });
      }

      // Popular services
      const list = document.getElementById('popularList');
      if (!popular.length) {
        list.innerHTML = '<li class="list-group-item text-center text-muted">Sin datos</li>';
      } else {
        list.innerHTML = popular.slice(0, 8).map((s, i) => `
          <li class="list-group-item d-flex justify-content-between align-items-center">
            <span><span class="badge bg-warning text-dark me-2">${i+1}</span>Servicio #${s.serviceId}</span>
            <span class="badge bg-secondary rounded-pill">${s.count} veces</span>
          </li>`).join('');
      }
    } catch (err) {
      document.getElementById('reportStats').innerHTML = `<div class="col-12 alert alert-danger">${err.message}</div>`;
    }
  }
};
