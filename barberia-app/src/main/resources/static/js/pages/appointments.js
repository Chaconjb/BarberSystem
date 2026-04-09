/**
 * Appointments — Gestión de citas con calendario.
 * Requisitos: 2.1, 2.7, 2.8, 13.2, 13.3, 13.4
 */
const AppointmentsPage = {
  calendar: null,

  async render(container) {
    container.innerHTML = `
      <div class="d-flex justify-content-between align-items-center mb-3">
        <h5 class="mb-0">Gestión de Citas</h5>
        <button class="btn btn-warning fw-bold" onclick="AppointmentsPage.openNew()">
          <i class="bi bi-plus-lg me-1"></i>Nueva Cita
        </button>
      </div>
      <div class="card border-0 shadow-sm p-3">
        <div id="calendar"></div>
      </div>`;

    await this._initCalendar();
  },

  async _initCalendar() {
    const el = document.getElementById('calendar');
    if (!el) return;

    const appointments = await Api.get('/appointments');
    const events = appointments.map(a => ({
      id: a.id,
      title: `${a.startTime?.substring(0,5)} — #${a.clientId}`,
      start: `${a.date}T${a.startTime}`,
      end:   `${a.date}T${a.endTime}`,
      color: this._statusColor(a.status),
      extendedProps: a
    }));

    if (this.calendar) { this.calendar.destroy(); }
    this.calendar = new FullCalendar.Calendar(el, {
      initialView: 'timeGridWeek',
      locale: 'es',
      headerToolbar: { left: 'prev,next today', center: 'title', right: 'dayGridMonth,timeGridWeek,timeGridDay' },
      events,
      eventClick: (info) => this.openDetail(info.event.extendedProps),
      height: 'auto'
    });
    this.calendar.render();
  },

  _statusColor(status) {
    const map = { SCHEDULED:'#0d6efd', CONFIRMED:'#0dcaf0', IN_PROGRESS:'#fd7e14',
                  COMPLETED:'#198754', CANCELLED:'#6c757d', NO_SHOW:'#dc3545' };
    return map[status] || '#6c757d';
  },

  async openNew() {
    const [employees, services] = await Promise.all([
      Api.get('/employees/active'),
      Api.get('/services/active')
    ]);

    const modal = new bootstrap.Modal(document.getElementById('appModal'));
    document.getElementById('appModalTitle').textContent = 'Nueva Cita';
    document.getElementById('appModalBody').innerHTML = `
      <form id="apptForm">
        <div class="row g-3">
          <div class="col-md-6">
            <label class="form-label">Barbero *</label>
            <select class="form-select" id="apptBarber" required>
              <option value="">Seleccionar...</option>
              ${employees.map(e => `<option value="${e.id}">${e.firstName} ${e.lastName}</option>`).join('')}
            </select>
          </div>
          <div class="col-md-6">
            <label class="form-label">Servicio *</label>
            <select class="form-select" id="apptService" required>
              <option value="">Seleccionar...</option>
              ${services.map(s => `<option value="${s.id}" data-duration="${s.duration}">${s.name} (${s.duration}min — $${s.price})</option>`).join('')}
            </select>
          </div>
          <div class="col-md-6">
            <label class="form-label">Fecha *</label>
            <input type="date" class="form-control" id="apptDate" min="${new Date().toISOString().split('T')[0]}" required>
          </div>
          <div class="col-md-6">
            <label class="form-label">Horario disponible *</label>
            <select class="form-select" id="apptSlot" required>
              <option value="">Seleccione barbero, servicio y fecha primero</option>
            </select>
          </div>
          <div class="col-12">
            <label class="form-label">ID Cliente *</label>
            <input type="number" class="form-control" id="apptClient" placeholder="ID del cliente" required>
          </div>
          <div class="col-12">
            <label class="form-label">Notas</label>
            <textarea class="form-control" id="apptNotes" rows="2"></textarea>
          </div>
        </div>
      </form>`;
    document.getElementById('appModalFooter').innerHTML = `
      <button class="btn btn-secondary" data-bs-dismiss="modal">Cancelar</button>
      <button class="btn btn-warning fw-bold" onclick="AppointmentsPage.saveNew()">Guardar Cita</button>`;
    modal.show();

    // Cargar slots al cambiar barbero/servicio/fecha
    const loadSlots = async () => {
      const barberId = document.getElementById('apptBarber').value;
      const serviceId = document.getElementById('apptService').value;
      const date = document.getElementById('apptDate').value;
      if (!barberId || !serviceId || !date) return;
      try {
        const data = await Api.get(`/appointments/available-slots?barberId=${barberId}&date=${date}&serviceId=${serviceId}`);
        const sel = document.getElementById('apptSlot');
        sel.innerHTML = data.slots.length
          ? data.slots.map(s => `<option value="${s.startTime}">${s.startTime} — ${s.endTime}</option>`).join('')
          : '<option value="">Sin horarios disponibles</option>';
      } catch (e) { console.error(e); }
    };
    ['apptBarber','apptService','apptDate'].forEach(id =>
      document.getElementById(id).addEventListener('change', loadSlots));
  },

  async saveNew() {
    const barberId  = document.getElementById('apptBarber').value;
    const serviceId = document.getElementById('apptService').value;
    const date      = document.getElementById('apptDate').value;
    const startTime = document.getElementById('apptSlot').value;
    const clientId  = document.getElementById('apptClient').value;
    const notes     = document.getElementById('apptNotes').value;

    if (!barberId || !serviceId || !date || !startTime || !clientId) {
      alert('Completa todos los campos obligatorios'); return;
    }
    try {
      await Api.post('/appointments', { barberId: +barberId, serviceId: +serviceId,
        clientId: +clientId, date, startTime, notes });
      bootstrap.Modal.getInstance(document.getElementById('appModal')).hide();
      this.render(document.getElementById('pageContent'));
    } catch (e) { alert(e.message); }
  },

  openDetail(appt) {
    const modal = new bootstrap.Modal(document.getElementById('appModal'));
    document.getElementById('appModalTitle').textContent = `Cita #${appt.id}`;
    document.getElementById('appModalBody').innerHTML = `
      <dl class="row">
        <dt class="col-4">Fecha</dt><dd class="col-8">${appt.date}</dd>
        <dt class="col-4">Hora</dt><dd class="col-8">${appt.startTime?.substring(0,5)} — ${appt.endTime?.substring(0,5)}</dd>
        <dt class="col-4">Estado</dt><dd class="col-8"><span class="badge badge-${appt.status}">${appt.status}</span></dd>
        <dt class="col-4">Precio</dt><dd class="col-8">$${appt.price}</dd>
        <dt class="col-4">Notas</dt><dd class="col-8">${appt.notes || '—'}</dd>
      </dl>`;
    const canAct = ['SCHEDULED','CONFIRMED','IN_PROGRESS'].includes(appt.status);
    document.getElementById('appModalFooter').innerHTML = `
      <button class="btn btn-secondary" data-bs-dismiss="modal">Cerrar</button>
      ${canAct ? `
        <button class="btn btn-success" onclick="AppointmentsPage.complete(${appt.id})">Completar</button>
        <button class="btn btn-secondary" onclick="AppointmentsPage.noShow(${appt.id})">No Show</button>
        <button class="btn btn-danger" onclick="AppointmentsPage.cancel(${appt.id})">Cancelar</button>
      ` : ''}`;
    modal.show();
  },

  async complete(id) {
    try {
      await Api.patch(`/appointments/${id}/complete`);
      bootstrap.Modal.getInstance(document.getElementById('appModal')).hide();
      this.render(document.getElementById('pageContent'));
    } catch (e) { alert(e.message); }
  },

  async noShow(id) {
    try {
      await Api.patch(`/appointments/${id}/no-show`);
      bootstrap.Modal.getInstance(document.getElementById('appModal')).hide();
      this.render(document.getElementById('pageContent'));
    } catch (e) { alert(e.message); }
  },

  async cancel(id) {
    const reason = prompt('Motivo de cancelación (opcional):') || '';
    try {
      await Api.delete(`/appointments/${id}?reason=${encodeURIComponent(reason)}`);
      bootstrap.Modal.getInstance(document.getElementById('appModal')).hide();
      this.render(document.getElementById('pageContent'));
    } catch (e) { alert(e.message); }
  }
};
