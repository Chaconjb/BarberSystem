/**
 * Employees — Gestión de empleados y horarios.
 * Requisitos: 5.2, NF-3
 */
const EmployeesPage = {
  async render(container) {
    container.innerHTML = `
      <div class="d-flex justify-content-between align-items-center mb-3">
        <h5 class="mb-0">Empleados</h5>
        <button class="btn btn-warning fw-bold" onclick="EmployeesPage.openForm()">
          <i class="bi bi-plus-lg me-1"></i>Nuevo Empleado
        </button>
      </div>
      <div class="row g-3" id="employeesGrid"><div class="col-12 text-center py-4"><div class="spinner-border text-warning"></div></div></div>`;

    await this._load();
  },

  async _load() {
    try {
      const employees = await Api.get('/employees');
      const grid = document.getElementById('employeesGrid');
      if (!employees.length) {
        grid.innerHTML = '<div class="col-12 text-center text-muted py-4">No hay empleados registrados</div>';
        return;
      }
      grid.innerHTML = employees.map(e => `
        <div class="col-md-4">
          <div class="card border-0 shadow-sm h-100">
            <div class="card-body">
              <div class="d-flex align-items-center gap-3 mb-3">
                <div class="icon-box bg-warning bg-opacity-10 text-warning" style="width:48px;height:48px;border-radius:50%;display:flex;align-items:center;justify-content:center;font-size:1.4rem">
                  <i class="bi bi-person"></i>
                </div>
                <div>
                  <div class="fw-bold">${e.firstName} ${e.lastName}</div>
                  <span class="badge bg-secondary">${e.role}</span>
                  <span class="badge ${e.isActive ? 'bg-success' : 'bg-danger'} ms-1">${e.isActive ? 'Activo' : 'Inactivo'}</span>
                </div>
              </div>
              <div class="small text-muted">
                <div><i class="bi bi-telephone me-1"></i>${e.phone || '—'}</div>
                <div><i class="bi bi-envelope me-1"></i>${e.email || '—'}</div>
              </div>
            </div>
            <div class="card-footer bg-transparent d-flex gap-2">
              <button class="btn btn-sm btn-outline-primary flex-fill" onclick="EmployeesPage.openForm(${e.id})">
                <i class="bi bi-pencil me-1"></i>Editar
              </button>
              <button class="btn btn-sm btn-outline-secondary flex-fill" onclick="EmployeesPage.openSchedule(${e.id})">
                <i class="bi bi-clock me-1"></i>Horario
              </button>
            </div>
          </div>
        </div>`).join('');
    } catch (err) {
      document.getElementById('employeesGrid').innerHTML = `<div class="col-12 alert alert-danger">${err.message}</div>`;
    }
  },

  async openForm(id = null) {
    let emp = {};
    if (id) emp = await Api.get(`/employees/${id}`);

    const modal = new bootstrap.Modal(document.getElementById('appModal'));
    document.getElementById('appModalTitle').textContent = id ? 'Editar Empleado' : 'Nuevo Empleado';
    document.getElementById('appModalBody').innerHTML = `
      <div class="row g-3">
        <div class="col-md-6">
          <label class="form-label">Nombre *</label>
          <input type="text" class="form-control" id="eFirstName" value="${emp.firstName || ''}" required>
        </div>
        <div class="col-md-6">
          <label class="form-label">Apellido *</label>
          <input type="text" class="form-control" id="eLastName" value="${emp.lastName || ''}" required>
        </div>
        <div class="col-md-6">
          <label class="form-label">Teléfono</label>
          <input type="text" class="form-control" id="ePhone" value="${emp.phone || ''}">
        </div>
        <div class="col-md-6">
          <label class="form-label">Email</label>
          <input type="email" class="form-control" id="eEmail" value="${emp.email || ''}">
        </div>
        <div class="col-md-6">
          <label class="form-label">Rol *</label>
          <select class="form-select" id="eRole">
            <option value="BARBER" ${emp.role==='BARBER'?'selected':''}>Barbero</option>
            <option value="RECEPTIONIST" ${emp.role==='RECEPTIONIST'?'selected':''}>Recepcionista</option>
            <option value="ADMIN" ${emp.role==='ADMIN'?'selected':''}>Administrador</option>
          </select>
        </div>
        <div class="col-md-6">
          <label class="form-label">Fecha de Contratación *</label>
          <input type="date" class="form-control" id="eHireDate" value="${emp.hireDate || ''}" required>
        </div>
        <div class="col-md-6">
          <label class="form-label">Comisión (%)</label>
          <input type="number" class="form-control" id="eCommission" value="${emp.commissionRate || ''}" min="0" max="100">
        </div>
      </div>`;
    document.getElementById('appModalFooter').innerHTML = `
      <button class="btn btn-secondary" data-bs-dismiss="modal">Cancelar</button>
      <button class="btn btn-warning fw-bold" onclick="EmployeesPage.save(${id || 'null'})">Guardar</button>`;
    modal.show();
  },

  async save(id) {
    const body = {
      firstName:      document.getElementById('eFirstName').value.trim(),
      lastName:       document.getElementById('eLastName').value.trim(),
      phone:          document.getElementById('ePhone').value.trim() || null,
      email:          document.getElementById('eEmail').value.trim() || null,
      role:           document.getElementById('eRole').value,
      hireDate:       document.getElementById('eHireDate').value,
      commissionRate: document.getElementById('eCommission').value || null,
    };
    try {
      if (id) await Api.put(`/employees/${id}`, body);
      else    await Api.post('/employees', body);
      bootstrap.Modal.getInstance(document.getElementById('appModal')).hide();
      this.render(document.getElementById('pageContent'));
    } catch (e) { alert(e.message); }
  },

  async openSchedule(id) {
    const emp = await Api.get(`/employees/${id}`);
    const days = ['monday','tuesday','wednesday','thursday','friday','saturday','sunday'];
    const dayNames = { monday:'Lunes', tuesday:'Martes', wednesday:'Miércoles',
                       thursday:'Jueves', friday:'Viernes', saturday:'Sábado', sunday:'Domingo' };
    let schedule = {};
    try { schedule = emp.schedule ? JSON.parse(emp.schedule) : {}; } catch(e) {}

    const modal = new bootstrap.Modal(document.getElementById('appModal'));
    document.getElementById('appModalTitle').textContent = `Horario — ${emp.firstName} ${emp.lastName}`;
    document.getElementById('appModalBody').innerHTML = `
      <div class="table-responsive">
        <table class="table table-sm">
          <thead><tr><th>Día</th><th>Trabaja</th><th>Inicio</th><th>Fin</th><th>Descanso inicio</th><th>Descanso fin</th></tr></thead>
          <tbody>
            ${days.map(d => {
              const ds = schedule[d] || {};
              return `<tr>
                <td>${dayNames[d]}</td>
                <td><input type="checkbox" class="form-check-input day-check" data-day="${d}" ${ds.startTime ? 'checked' : ''}></td>
                <td><input type="time" class="form-control form-control-sm" id="s_${d}_start" value="${ds.startTime || '09:00'}"></td>
                <td><input type="time" class="form-control form-control-sm" id="s_${d}_end" value="${ds.endTime || '18:00'}"></td>
                <td><input type="time" class="form-control form-control-sm" id="s_${d}_bstart" value="${ds.breakStart || ''}"></td>
                <td><input type="time" class="form-control form-control-sm" id="s_${d}_bend" value="${ds.breakEnd || ''}"></td>
              </tr>`;
            }).join('')}
          </tbody>
        </table>
      </div>`;
    document.getElementById('appModalFooter').innerHTML = `
      <button class="btn btn-secondary" data-bs-dismiss="modal">Cancelar</button>
      <button class="btn btn-warning fw-bold" onclick="EmployeesPage.saveSchedule(${id})">Guardar Horario</button>`;
    modal.show();
  },

  async saveSchedule(id) {
    const days = ['monday','tuesday','wednesday','thursday','friday','saturday','sunday'];
    const schedule = {};
    days.forEach(d => {
      const checked = document.querySelector(`[data-day="${d}"]`)?.checked;
      if (checked) {
        const entry = {
          startTime: document.getElementById(`s_${d}_start`).value,
          endTime:   document.getElementById(`s_${d}_end`).value,
        };
        const bs = document.getElementById(`s_${d}_bstart`).value;
        const be = document.getElementById(`s_${d}_bend`).value;
        if (bs && be) { entry.breakStart = bs; entry.breakEnd = be; }
        schedule[d] = entry;
      }
    });
    try {
      await Api.put(`/employees/${id}/schedule`, schedule);
      bootstrap.Modal.getInstance(document.getElementById('appModal')).hide();
      alert('Horario guardado correctamente');
    } catch (e) { alert(e.message); }
  }
};
