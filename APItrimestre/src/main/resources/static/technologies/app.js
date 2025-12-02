// Front de tecnologias: lista, busca, crea y borra (sin edicion).
const API_BASE = 'http://localhost:8080/api/v1/technologies';
const listEl = document.getElementById('list');
const messageEl = document.getElementById('message');
const form = document.getElementById('form');

// Muestra mensajes
const showMessage = (msg, type = '') => {
  messageEl.textContent = msg;
  messageEl.className = 'alert ' + type;
  messageEl.style.display = 'block';
};

// Convierte "1,2" en [{id:1},{id:2}]
const parseProjectIds = (value) =>
  value
    .split(',')
    .map((v) => v.trim())
    .filter(Boolean)
    .map((id) => ({ id: Number(id) }));

// Pinta la tabla de tecnologias
const renderList = (items) => {
  if (!items || !items.length) {
    listEl.innerHTML = '<p>No hay tecnologias.</p>';
    return;
  }
  const rows = items
    .map(
      (t) => `
    <tr>
      <td>${t.techId ?? ''}</td>
      <td>${t.techName ?? ''}</td>
      <td class="flex" style="gap:6px;">
        <button class="btn btn-danger" data-del="${t.techId}">Borrar</button>
      </td>
    </tr>`
    )
    .join('');
  listEl.innerHTML = `<table class="table">
    <thead><tr><th>ID</th><th>Nombre</th><th></th></tr></thead>
    <tbody>${rows}</tbody></table>`;
};

// GET /technologies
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
    showMessage('Error cargando tecnologias', 'error');
  }
}

// GET /technologies/search/{name}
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

// GET /technologies/{id} (no se usa para editar, pero disponible)
async function loadDetail(id) {
  const res = await fetch(`${API_BASE}/${id}`);
  if (!res.ok) return null;
  return res.json();
}

// DELETE /technologies/{id}
async function remove(id) {
  if (!confirm('Borrar tecnologia ' + id + '?')) return;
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

function fillForm(t) {
  // Edicion deshabilitada; no rellenamos formulario
}

// Borrar desde la tabla
listEl.addEventListener('click', async (e) => {
  const idDel = e.target.dataset.del;
  if (idDel) remove(idDel);
});

// Borrar por ID manual
document.getElementById('btn-delete').addEventListener('click', () => {
  const id = form.deleteId.value.trim();
  if (id) remove(id);
});

// Cargar todos / buscar
document.getElementById('btn-load').addEventListener('click', loadAll);
document.getElementById('btn-search').addEventListener('click', search);

// Submit -> POST (crear)
form.addEventListener('submit', async (e) => {
  e.preventDefault();
  const data = {
    techName: form.techName.value,
    projects: parseProjectIds(form.projects.value || ''),
  };
  try {
    const res = await fetch(API_BASE, {
      method: 'POST', // MOD: solo crear, no editar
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
