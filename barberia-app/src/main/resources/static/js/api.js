/**
 * api.js — Cliente HTTP base con JWT automático.
 * Requisitos: NF-1, NF-3, NF-6
 */
const API_BASE = '/api';

const Api = {
  async request(method, path, body = null) {
    const token = localStorage.getItem('token');
    const headers = { 'Content-Type': 'application/json' };
    if (token) headers['Authorization'] = 'Bearer ' + token;

    const opts = { method, headers };
    if (body) opts.body = JSON.stringify(body);

    const res = await fetch(API_BASE + path, opts);

    if (res.status === 401) {
      Auth.logout();
      window.location.href = '/login.html';
      throw new Error('Sesión expirada');
    }

    if (res.status === 204) return null;

    const data = await res.json().catch(() => ({}));

    if (!res.ok) {
      throw new Error(data.message || `Error ${res.status}`);
    }
    return data;
  },

  get:    (path)        => Api.request('GET',    path),
  post:   (path, body)  => Api.request('POST',   path, body),
  put:    (path, body)  => Api.request('PUT',    path, body),
  patch:  (path, body)  => Api.request('PATCH',  path, body),
  delete: (path)        => Api.request('DELETE', path),
};
