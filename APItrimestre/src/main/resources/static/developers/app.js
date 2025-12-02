// Front de developers: carga, busca, crea/edita, borra y refleja en tabla.
const API_BASE = 'http://localhost:8080/api/v1/developers';
const listEl = document.getElementById('list');
const messageEl = document.getElementById('message');
const form = document.getElementById('form');

// Muestra mensajes de estado
const showMessage = (msg, type = '') => {
  messageEl.textContent = msg;
  messageEl.className = 'alert ' + type;
  messageEl.style.display = 'block';
};

const parseProjectIds = (value) =>
  value
    .split(',')
    .map((v) => v.trim())
    .filter(Boolean)
    .map((id) => ({ id: Number(id) }));

// Pinta la tabla de developers
const renderList = (items) => {
  if (!items || !items.length) {
    listEl.innerHTML = '<p>No hay developers.</p>';
    return;
  }
  const rows = items
    .map(
      (d) => `
    <tr>
      <td>${d.id ?? ''}</td>
      <td>${d.name ?? ''}</td>
      <td>${d.surname ?? ''}</td>
      <td class="flex" style="gap:6px;">
        <button class="btn btn-secondary" data-edit="${d.id}">Editar</button>
        <button class="btn btn-danger" data-del="${d.id}">Borrar</button>
      </td>
    </tr>`
    )
    .join('');
  listEl.innerHTML = `<table class="table">
    <thead><tr><th>ID</th><th>Nombre</th><th>Apellidos</th><th></th></tr></thead>
    <tbody>${rows}</tbody></table>`;
};

// GET /developers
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
    showMessage('Error cargando developers', 'error');
  }
}

// GET /developers/search/{name}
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

// GET /developers/{id}
async function loadDetail(id) {
  const res = await fetch(`${API_BASE}/${id}`);
  if (!res.ok) return null;
  return res.json();
}

// DELETE /developers/{id}
async function remove(id) {
  if (!confirm('Borrar developer ' + id + '?')) return;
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

// Rellena el formulario con datos existentes
function fillForm(d) {
  form.id.value = d.id ?? '';
  form.name.value = d.name ?? '';
  form.surname.value = d.surname ?? '';
  form.email.value = d.email ?? '';
  form.linUrl.value = d.linUrl ?? '';
  form.gitUrl.value = d.gitUrl ?? '';
  form.projects.value = (d.projects || []).map((p) => p.id).join(', ');
  window.scrollTo({ top: 0, behavior: 'smooth' });
}

// Acciones de la tabla (editar/borrar)
listEl.addEventListener('click', async (e) => {
  const idEdit = e.target.dataset.edit;
  const idDel = e.target.dataset.del;
  if (idEdit) {
    const detail = await loadDetail(idEdit);
    if (detail) {
      fillForm(detail);
    } else {
      showMessage('No se encontro el developer', 'error');
    }
  }
  if (idDel) remove(idDel);
});

// Borrar por ID manual
document.getElementById('btn-delete').addEventListener('click', () => {
  const id = form.id.value.trim();
  if (id) remove(id);
});

// Cargar todo / buscar
document.getElementById('btn-load').addEventListener('click', loadAll);
document.getElementById('btn-search').addEventListener('click', search);

// POST o PUT segun tenga ID
form.addEventListener('submit', async (e) => {
  e.preventDefault();
  const data = {
    name: form.name.value,
    surname: form.surname.value,
    email: form.email.value,
    linUrl: form.linUrl.value,
    gitUrl: form.gitUrl.value,
    projects: parseProjectIds(form.projects.value || ''),
  };
  const id = form.id.value.trim();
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
