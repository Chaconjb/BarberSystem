/**
 * Clients — Gestión de clientes.
 * Requisitos: 4.4, 4.5, 4.6, 4.7, NF-3
 */
const ClientsPage = {
  async render(container) {
    container.innerHTML = `
      <div class="d-flex justify-content-between align-items-center mb-3">
        <h5 class="mb-0">Clientes</h5>
        <button class="btn btn-warning fw-bold" onclick="ClientsPage.openForm()">
          <i class="bi bi-plus-lg me-1"></i>Nuevo Cliente
        </button>
      </div>
      <div class="card border-0 shadow-sm mb-3">
        <div class="card-body pb-0">
          <div class="input-group mb-3">
            <span class="input-group-text"><i class="bi bi-search"></i></span>
            <input type="text" class="form-control" id="clientSearch" placeholder="Buscar por nombre o teléfono...">
          </div>
        </div>
      </div>
      <div class="card border-0 shadow-sm">
        <div class="card-body p-0">
          <div class="table-responsive">
            <table class="table table-hover mb-0">
              <thead class="table-light">
                <tr><th>Nombre</th><th>Teléfono</th><th>Email</th><th>Visitas</th><th>Total Gastado</th><th>Acciones</th></tr>
              </thead>
              <tbody id="clientsBody"><tr><td colspan="6" class="text-center py-3">Cargando...</td></tr></tbody>
            </table>
          </div>
        </div>
      </div>`;

    await this._loadClients();

    let searchTimer;
    document.getElementById('clientSearch').addEventListener('input', (e) => {
      clearTimeout(searchTimer);
      searchTimer = setTimeout(() => this._loadClients(e.target.value), 300);
    });
  },

  async _loadClients(query = '') {
    try {
      const url = query ? `/clients/search?q=${encodeURIComponent(query)}` : '/clients';
      const clients = await Api.get(url);
      const tbody = document.getElementById('clientsBody');
      if (!clients.length) {
        tbody.innerHTML = '<tr><td colspan="6" class="text-center text-muted py-3">No se encontraron clientes</td></tr>';
        return;
      }
      tbody.innerHTML = clients.map(c => `
        <tr>
          <td>${c.firstName} ${c.lastName}</td>
          <td>${c.phone}</td>
          <td>${c.email || '—'}</td>
          <td>${c.totalVisits}</td>
          <td>$${(c.totalSpent || 0).toFixed(2)}</td>
          <td>
            <button class="btn btn-sm btn-outline-primary me-1" onclick="ClientsPage.openForm(${c.id})"><i class="bi bi-pencil"></i></button>
            <button class="btn btn-sm btn-outline-danger" onclick="ClientsPage.delete(${c.id})"><i class="bi bi-trash"></i></button>
          </td>
        </tr>`).join('');
    } catch (e) {
      document.getElementById('clientsBody').innerHTML = `<tr><td colspan="6" class="text-danger">${e.message}</td></tr>`;
    }
  },

  async openForm(id = null) {
    let client = {};
    if (id) client = await Api.get(`/clients/${id}`);

    const modal = new bootstrap.Modal(document.getElementById('appModal'));
    document.getElementById('appModalTitle').textContent = id ? 'Editar Cliente' : 'Nuevo Cliente';
    document.getElementById('appModalBody').innerHTML = `
      <form id="clientForm">
        <div class="row g-3">
          <div class="col-md-6">
            <label class="form-label">Nombre *</label>
            <input type="text" class="form-control" id="cFirstName" value="${client.firstName || ''}" required>
          </div>
          <div class="col-md-6">
            <label class="form-label">Apellido *</label>
            <input type="text" class="form-control" id="cLastName" value="${client.lastName || ''}" required>
          </div>
          <div class="col-md-6">
            <label class="form-label">Teléfono *</label>
            <input type="text" class="form-control" id="cPhone" value="${client.phone || ''}" required>
          </div>
          <div class="col-md-6">
            <label class="form-label">Email</label>
            <input type="email" class="form-control" id="cEmail" value="${client.email || ''}">
          </div>
          <div class="col-md-6">
            <label class="form-label">Fecha de Nacimiento</label>
            <input type="date" class="form-control" id="cBirthDate" value="${client.birthDate || ''}">
          </div>
          <div class="col-md-6">
            <label class="form-label">Género</label>
            <select class="form-select" id="cGender">
              <option value="">Sin especificar</option>
              <option value="MALE" ${client.gender==='MALE'?'selected':''}>Masculino</option>
              <option value="FEMALE" ${client.gender==='FEMALE'?'selected':''}>Femenino</option>
              <option value="OTHER" ${client.gender==='OTHER'?'selected':''}>Otro</option>
            </select>
          </div>
          <div class="col-12">
            <label class="form-label">Notas</label>
            <textarea class="form-control" id="cNotes" rows="2">${client.notes || ''}</textarea>
          </div>
        </div>
      </form>`;
    document.getElementById('appModalFooter').innerHTML = `
      <button class="btn btn-secondary" data-bs-dismiss="modal">Cancelar</button>
      <button class="btn btn-warning fw-bold" onclick="ClientsPage.save(${id || 'null'})">Guardar</button>`;
    modal.show();
  },

  async save(id) {
    const body = {
      firstName: document.getElementById('cFirstName').value.trim(),
      lastName:  document.getElementById('cLastName').value.trim(),
      phone:     document.getElementById('cPhone').value.trim(),
      email:     document.getElementById('cEmail').value.trim() || null,
      birthDate: document.getElementById('cBirthDate').value || null,
      gender:    document.getElementById('cGender').value || null,
      notes:     document.getElementById('cNotes').value.trim() || null,
    };
    try {
      if (id) await Api.put(`/clients/${id}`, body);
      else    await Api.post('/clients', body);
      bootstrap.Modal.getInstance(document.getElementById('appModal')).hide();
      this.render(document.getElementById('pageContent'));
    } catch (e) { alert(e.message); }
  },

  async delete(id) {
    if (!confirm('¿Eliminar este cliente?')) return;
    try {
      await Api.delete(`/clients/${id}`);
      this.render(document.getElementById('pageContent'));
    } catch (e) { alert(e.message); }
  }
};
