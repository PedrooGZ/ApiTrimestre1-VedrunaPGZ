// Front de status: lista, busca, crea/edita y borra.
const API_BASE = 'http://localhost:8080/api/v1/status';
const listEl = document.getElementById('list');
const messageEl = document.getElementById('message');
const form = document.getElementById('form');

// Muestra mensajes de estado
const showMessage = (msg, type = '') => {
  messageEl.textContent = msg;
  messageEl.className = 'alert ' + type;
  messageEl.style.display = 'block';
};

// Pinta la tabla de status
const renderList = (items) => {
  if (!items || !items.length) {
    listEl.innerHTML = '<p>No hay status.</p>';
    return;
  }
  const rows = items
    .map(
      (s) => `
    <tr>
      <td>${s.statusId ?? ''}</td>
      <td>${s.statusName ?? ''}</td>
      <td class="flex" style="gap:6px;">
        <button class="btn btn-secondary" data-edit="${s.statusId}">Editar</button>
        <button class="btn btn-danger" data-del="${s.statusId}">Borrar</button>
      </td>
    </tr>`
    )
    .join('');
  listEl.innerHTML = `<table class="table">
    <thead><tr><th>ID</th><th>Nombre</th><th></th></tr></thead>
    <tbody>${rows}</tbody></table>`;
};

// GET /status
async function loadAll() {
  listEl.innerHTML = '<p>Cargando...</p>';
  try {
    const res = await fetch(API_BASE);
    if (res.status === 204) {
      renderList([]);
      return;
    }
    renderList(await res.json());
  } catch (e) {
    showMessage('Error cargando status', 'error');
  }
}

// GET /status/search/{name}
async function search() {
  const name = document.getElementById('search-name').value.trim();
  if (!name) return loadAll();
  listEl.innerHTML = '<p>Buscando...</p>';
  try {
    const res = await fetch(`${API_BASE}/search/${encodeURIComponent(name)}`);
    if (res.status === 204) {
      renderList([]);
      return;
    }
    renderList(await res.json());
  } catch (e) {
    showMessage('Error en busqueda', 'error');
  }
}

// DELETE /status/{id}
async function remove(id) {
  if (!confirm('Borrar status ' + id + '?')) return;
  try {
    const res = await fetch(`${API_BASE}/${id}`, { method: 'DELETE' });
    if (res.ok) {
      showMessage('Eliminado', 'success');
      loadAll();
    } else showMessage('No se pudo eliminar', 'error');
  } catch (e) {
    showMessage('Error eliminando', 'error');
  }
}

// Rellena formulario para editar
function fillForm(s) {
  form.statusId.value = s.statusId ?? '';
  form.statusName.value = s.statusName ?? '';
  window.scrollTo({ top: 0, behavior: 'smooth' });
}

// Acciones en tabla (editar/borrar)
listEl.addEventListener('click', (e) => {
  const idEdit = e.target.dataset.edit;
  const idDel = e.target.dataset.del;
  if (idEdit) {
    const row = e.target.closest('tr').children;
    fillForm({ statusId: idEdit, statusName: row[1].textContent });
  }
  if (idDel) remove(idDel);
});

// Borrar por ID manual
document.getElementById('btn-delete').addEventListener('click', () => {
  const id = form.statusId.value.trim();
  if (id) remove(id);
});

// Cargar todos / buscar
document.getElementById('btn-load').addEventListener('click', loadAll);
document.getElementById('btn-search').addEventListener('click', search);

// POST o PUT segun haya ID
form.addEventListener('submit', async (e) => {
  e.preventDefault();
  const data = { statusName: form.statusName.value };
  const id = form.statusId.value.trim();
  const method = id ? 'PUT' : 'POST';
  const url = id ? `${API_BASE}/${id}` : API_BASE;
  try {
    const res = await fetch(url, {
      method,
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data),
    });
    if (res.ok) {
      showMessage('Guardado correcto', 'success');
      loadAll();
    } else showMessage('Error guardando: ' + res.status, 'error');
  } catch (err) {
    showMessage('Error guardando', 'error');
  }
});

loadAll();
