/**
 * Services — Catálogo de servicios.
 * Requisitos: 6.4, 6.5, NF-3
 */
const ServicesPage = {
  async render(container) {
    container.innerHTML = `
      <div class="d-flex justify-content-between align-items-center mb-3">
        <h5 class="mb-0">Servicios</h5>
        <button class="btn btn-warning fw-bold" onclick="ServicesPage.openForm()">
          <i class="bi bi-plus-lg me-1"></i>Nuevo Servicio
        </button>
      </div>
      <div class="row g-3" id="servicesGrid"><div class="col-12 text-center py-4"><div class="spinner-border text-warning"></div></div></div>`;

    await this._load();
  },

  async _load() {
    try {
      const services = await Api.get('/services');
      const grid = document.getElementById('servicesGrid');
      if (!services.length) {
        grid.innerHTML = '<div class="col-12 text-center text-muted py-4">No hay servicios registrados</div>';
        return;
      }
      const categoryColors = { HAIRCUT:'primary', BEARD:'warning', SHAVE:'info',
                                COLORING:'danger', TREATMENT:'success', COMBO:'secondary' };
      grid.innerHTML = services.map(s => `
        <div class="col-md-4 col-lg-3">
          <div class="card border-0 shadow-sm h-100 ${!s.isActive ? 'opacity-50' : ''}">
            <div class="card-body">
              <div class="d-flex justify-content-between align-items-start mb-2">
                <span class="badge bg-${categoryColors[s.category] || 'secondary'}">${s.category || 'GENERAL'}</span>
                <span class="badge ${s.isActive ? 'bg-success' : 'bg-secondary'}">${s.isActive ? 'Activo' : 'Inactivo'}</span>
              </div>
              <h6 class="fw-bold">${s.name}</h6>
              <p class="text-muted small mb-2">${s.description || ''}</p>
              <div class="d-flex justify-content-between">
                <span class="text-warning fw-bold fs-5">$${s.price}</span>
                <span class="text-muted small"><i class="bi bi-clock me-1"></i>${s.duration} min</span>
              </div>
            </div>
            <div class="card-footer bg-transparent d-flex gap-2">
              <button class="btn btn-sm btn-outline-primary flex-fill" onclick="ServicesPage.openForm(${s.id})">
                <i class="bi bi-pencil"></i>
              </button>
              <button class="btn btn-sm btn-outline-${s.isActive ? 'danger' : 'success'} flex-fill"
                      onclick="ServicesPage.toggle(${s.id}, ${s.isActive})">
                <i class="bi bi-${s.isActive ? 'pause' : 'play'}"></i>
              </button>
            </div>
          </div>
        </div>`).join('');
    } catch (err) {
      document.getElementById('servicesGrid').innerHTML = `<div class="col-12 alert alert-danger">${err.message}</div>`;
    }
  },

  async openForm(id = null) {
    let svc = {};
    if (id) svc = await Api.get(`/services/${id}`);

    const modal = new bootstrap.Modal(document.getElementById('appModal'));
    document.getElementById('appModalTitle').textContent = id ? 'Editar Servicio' : 'Nuevo Servicio';
    document.getElementById('appModalBody').innerHTML = `
      <div class="row g-3">
        <div class="col-12">
          <label class="form-label">Nombre *</label>
          <input type="text" class="form-control" id="sName" value="${svc.name || ''}" required>
        </div>
        <div class="col-12">
          <label class="form-label">Descripción</label>
          <textarea class="form-control" id="sDesc" rows="2">${svc.description || ''}</textarea>
        </div>
        <div class="col-md-4">
          <label class="form-label">Duración (min) *</label>
          <select class="form-select" id="sDuration">
            ${[15,30,45,60,75,90,120,150,180,240].map(d =>
              `<option value="${d}" ${svc.duration===d?'selected':''}>${d} min</option>`).join('')}
          </select>
        </div>
        <div class="col-md-4">
          <label class="form-label">Precio *</label>
          <div class="input-group">
            <span class="input-group-text">$</span>
            <input type="number" class="form-control" id="sPrice" value="${svc.price || ''}" min="0.01" step="0.01" required>
          </div>
        </div>
        <div class="col-md-4">
          <label class="form-label">Categoría</label>
          <select class="form-select" id="sCategory">
            ${['HAIRCUT','BEARD','SHAVE','COLORING','TREATMENT','COMBO'].map(c =>
              `<option value="${c}" ${svc.category===c?'selected':''}>${c}</option>`).join('')}
          </select>
        </div>
      </div>`;
    document.getElementById('appModalFooter').innerHTML = `
      <button class="btn btn-secondary" data-bs-dismiss="modal">Cancelar</button>
      <button class="btn btn-warning fw-bold" onclick="ServicesPage.save(${id || 'null'})">Guardar</button>`;
    modal.show();
  },

  async save(id) {
    const body = {
      name:        document.getElementById('sName').value.trim(),
      description: document.getElementById('sDesc').value.trim() || null,
      duration:    +document.getElementById('sDuration').value,
      price:       +document.getElementById('sPrice').value,
      category:    document.getElementById('sCategory').value,
    };
    try {
      if (id) await Api.put(`/services/${id}`, body);
      else    await Api.post('/services', body);
      bootstrap.Modal.getInstance(document.getElementById('appModal')).hide();
      this.render(document.getElementById('pageContent'));
    } catch (e) { alert(e.message); }
  },

  async toggle(id, isActive) {
    if (isActive) {
      if (!confirm('¿Desactivar este servicio?')) return;
      try {
        await Api.delete(`/services/${id}`);
        this.render(document.getElementById('pageContent'));
      } catch (e) { alert(e.message); }
    } else {
      try {
        await Api.patch(`/services/${id}/activate`);
        this.render(document.getElementById('pageContent'));
      } catch (e) { alert(e.message); }
    }
  }
};
