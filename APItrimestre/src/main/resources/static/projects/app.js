// Front de projects: lista, busca, detalle para editar, crea/actualiza, borra.
const API_BASE = 'http://localhost:8080/api/v1/projects';
const listEl = document.getElementById('list');
const messageEl = document.getElementById('message');
const form = document.getElementById('form');

// Muestra mensajes en pantalla
const showMessage = (msg, type = '') => {
  messageEl.textContent = msg;
  messageEl.className = 'alert ' + type;
  messageEl.style.display = 'block';
};

// Convierte "1,2,3" en [1,2,3]
const parseIds = (value) =>
  value
    .split(',')
    .map((v) => v.trim())
    .filter(Boolean)
    .map((id) => Number(id));

// Pinta la tabla de proyectos (usa Full DTO)
const renderList = (items) => {
  if (!items || !items.length) {
    listEl.innerHTML = '<p>No hay proyectos.</p>';
    return;
  }
  const rows = items
    .map((p) => {
      const devs = (p.developers || [])
        .map((d) => [d.name, d.surname].filter(Boolean).join(' '))
        .filter(Boolean)
        .join(', ');
      const techs = (p.technologies || [])
        .map((t) => t.techName)
        .filter(Boolean)
        .join(', ');
      return `
      <tr>
        <td>${p.id ?? ''}</td>
        <td>${p.name ?? ''}</td>
        <td>${p.status?.statusName ?? ''}</td>
        <td>${devs}</td>
        <td>${techs}</td>
        <td>${p.startDate ?? ''}</td>
        <td>${p.endDate ?? ''}</td>
        <td class="flex" style="gap:6px;">
          <button class="btn btn-secondary" data-edit="${p.id}">Editar</button>
          <button class="btn btn-danger" data-del="${p.id}">Borrar</button>
        </td>
      </tr>`;
    })
    .join('');
  listEl.innerHTML = `<table class="table">
    <thead><tr><th>ID</th><th>Nombre</th><th>Status</th><th>Developers</th><th>Tecnologias</th><th>Inicio</th><th>Fin</th><th></th></tr></thead>
    <tbody>${rows}</tbody></table>`;
};


// GET /projects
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
    showMessage('Error cargando proyectos', 'error');
  }
}

// GET /projects/search/{word}
async function search() {
  const word = document.getElementById('search-word').value.trim();
  if (!word) return loadAll();
  listEl.innerHTML = '<p>Buscando...</p>';
  try {
    const res = await fetch(`${API_BASE}/search/${encodeURIComponent(word)}`);
    if (res.status === 204) {
      renderList([]);
      return;
    }
    renderList(await res.json());
  } catch (e) {
    showMessage('Error en la busqueda', 'error');
  }
}

// GET /projects/id/{id}
async function loadDetail(id) {
  const res = await fetch(`${API_BASE}/id/${id}`);
  if (!res.ok) return null;
  return res.json();
}

// DELETE /projects/{id}
async function remove(id) {
  if (!confirm('Borrar proyecto ' + id + '?')) return;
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

// Rellena el formulario con los datos del proyecto (para editar)
function fillForm(p) {
  form.id.value = p.id ?? '';
  form.name.value = p.name ?? '';
  form.description.value = p.description ?? '';
  form.startDate.value = p.startDate ?? '';
  form.endDate.value = p.endDate ?? '';
  form.repUrl.value = p.repUrl ?? '';
  form.demUrl.value = p.demUrl ?? '';
  form.picture.value = p.picture ?? '';
  form.statusId.value = p.status?.statusId ?? '';
  form.developers.value = (p.developers || []).map((d) => d.id).join(', ');
  form.technologies.value = (p.technologies || []).map((t) => t.techId).join(', ');
  window.scrollTo({ top: 0, behavior: 'smooth' });
}

// Acciones en tabla (editar/borrar)
listEl.addEventListener('click', async (e) => {
  const idEdit = e.target.dataset.edit;
  const idDel = e.target.dataset.del;
  if (idEdit) {
    const detail = await loadDetail(idEdit);
    if (detail) {
      fillForm(detail);
    } else {
      showMessage('No se encontro el proyecto', 'error');
    }
  }
  if (idDel) remove(idDel);
});

// Borrar por ID manual
document.getElementById('btn-delete').addEventListener('click', () => {
  const id = form.id.value.trim();
  if (id) remove(id);
});

// Cargar todos / buscar
document.getElementById('btn-load').addEventListener('click', loadAll);
document.getElementById('btn-search').addEventListener('click', search);

// Submit -> POST (crear) o PUT (editar) segun haya ID
form.addEventListener('submit', async (e) => {
  e.preventDefault();
  const developerBasics = parseIds(form.developers.value || '').map((id) => ({ id }));
  const technologyBasics = parseIds(form.technologies.value || '').map((techId) => ({ techId }));
  const data = {
    name: form.name.value,
    description: form.description.value,
    startDate: form.startDate.value || null,
    endDate: form.endDate.value || null,
    repUrl: form.repUrl.value,
    demUrl: form.demUrl.value,
    picture: form.picture.value,
    status: form.statusId.value ? { statusId: Number(form.statusId.value) } : null,
    developers: developerBasics,
    technologies: technologyBasics,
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
