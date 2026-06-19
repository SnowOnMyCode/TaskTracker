// ---------- Auth state ----------
let authHeader = sessionStorage.getItem('authHeader');   // "Basic xxxx" or null
const authView = document.getElementById('auth-view');
const appView  = document.getElementById('app-view');

// fetch wrapper that attaches the auth header
async function authFetch(url, options = {}) {
    const headers = options.headers || {};
    if (authHeader) headers['Authorization'] = authHeader;
    return fetch(url, { ...options, headers });
}

function showApp(username) {
    authView.classList.add('hidden');
    appView.classList.remove('hidden');
    document.getElementById('current-user').textContent = 'Logged in as ' + username + ' ';
    loadUsers().catch(console.error);
    loadProjects().catch(console.error);
}
function showLogin() {
    appView.classList.add('hidden');
    authView.classList.remove('hidden');
}

// ---------- Login ----------
document.getElementById('login-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const username = document.getElementById('login-username').value;
    const password = document.getElementById('login-password').value;
    const header = 'Basic ' + btoa(username + ':' + password);   // encode credentials

    const res = await fetch('/api/auth/me', { headers: { 'Authorization': header } });
    if (res.ok) {
        authHeader = header;
        sessionStorage.setItem('authHeader', header);
        const data = await res.json();
        showApp(data.username);
    } else {
        document.getElementById('login-error').textContent = 'Invalid username or password';
    }
});

// ---------- Register (no auth) ----------
document.getElementById('register-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const newUser = {
        username: document.getElementById('reg-username').value,
        email:    document.getElementById('reg-email').value,
        password: document.getElementById('reg-password').value
    };
    const res = await fetch('/api/users', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(newUser)
    });
    const out = document.getElementById('register-error');
    if (res.ok) { out.textContent = 'Registered! You can now log in.'; e.target.reset(); }
    else        { out.textContent = 'Error: ' + JSON.stringify(await res.json()); }
});

// ---------- Logout ----------
document.getElementById('logout-btn').addEventListener('click', () => {
    authHeader = null;
    sessionStorage.removeItem('authHeader');
    showLogin();
});

// ---------- Tabs ----------
document.querySelectorAll('.tab-btn').forEach(btn => {
    btn.addEventListener('click', () => {
        document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
        document.querySelectorAll('.tab-panel').forEach(p => p.classList.add('hidden'));
        btn.classList.add('active');
        document.getElementById('tab-' + btn.dataset.tab).classList.remove('hidden');
    });
});

// ---------- Users ----------
const userForm = document.getElementById('user-form');
const userList = document.getElementById('user-list');
const userError = document.getElementById('user-error');
async function loadUsers() {
    const res = await authFetch('/api/users');
    const page = await res.json();
    userList.innerHTML = '';
    page.content.forEach(u => {
        const li = document.createElement('li');
        li.textContent = `#${u.id} — ${u.username} (${u.email})`;
        userList.appendChild(li);
    });
}
userForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    userError.textContent = '';
    const newUser = {
        username: document.getElementById('username').value,
        email:    document.getElementById('email').value,
        password: document.getElementById('password').value
    };
    const res = await authFetch('/api/users', {
        method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(newUser)
    });
    if (res.ok) { userForm.reset(); await loadUsers(); }
    else { userError.textContent = 'Error: ' + JSON.stringify(await res.json()); }
});

// ---------- Projects ----------
const projectForm = document.getElementById('project-form');
const projectList = document.getElementById('project-list');
const projectError = document.getElementById('project-error');
async function loadProjects() {
    const res = await authFetch('/api/projects');
    const page = await res.json();
    projectList.innerHTML = '';
    page.content.forEach(p => {
        const li = document.createElement('li');
        li.textContent = `#${p.id} — ${p.name} (owner: ${p.ownerUsername})`;
        projectList.appendChild(li);
    });
}
projectForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    projectError.textContent = '';
    const newProject = {
        name:        document.getElementById('project-name').value,
        description: document.getElementById('project-description').value,
        userId:      Number(document.getElementById('project-userId').value)
    };
    const res = await authFetch('/api/projects', {
        method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(newProject)
    });
    if (res.ok) { projectForm.reset(); await loadProjects(); }
    else { projectError.textContent = 'Error: ' + JSON.stringify(await res.json()); }
});

// ---------- Tasks ----------
const taskForm = document.getElementById('task-form');
const taskList = document.getElementById('task-list');
const taskError = document.getElementById('task-error');
taskForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    taskError.textContent = '';
    const projectId   = document.getElementById('task-projectId').value;
    const assigneeRaw = document.getElementById('task-assigneeId').value;
    const dueRaw      = document.getElementById('task-dueDate').value;
    const newTask = {
        title:       document.getElementById('task-title').value,
        description: document.getElementById('task-description').value,
        status:      document.getElementById('task-status').value,
        priority:    document.getElementById('task-priority').value,
        dueDate:     dueRaw || null,
        assigneeId:  assigneeRaw ? Number(assigneeRaw) : null
    };
    const res = await authFetch(`/api/projects/${projectId}/tasks`, {
        method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(newTask)
    });
    if (res.ok) {
        taskForm.reset();
        taskError.style.color = '#16a34a';        // green
        taskError.textContent = 'Task created ✓';
    } else {
        taskError.style.color = '';               // back to red (.error)
        taskError.textContent = 'Error: ' + JSON.stringify(await res.json());
    }
});
document.getElementById('load-tasks-btn').addEventListener('click', loadTasks);
async function loadTasks() {
    const projectId = document.getElementById('filter-projectId').value;
    const status    = document.getElementById('filter-status').value;
    if (!projectId) { taskError.textContent = 'Enter a project id'; return; }
    let url = `/api/projects/${projectId}/tasks`;
    if (status) url += `?status=${status}`;
    const res = await authFetch(url);
    if (!res.ok) { taskError.textContent = 'Error loading tasks'; return; }
    const page = await res.json();
    taskList.innerHTML = '';
    page.content.forEach(t => {
        const li = document.createElement('li');
        const assignee = t.assigneeUsername ?? 'unassigned';
        li.textContent = `#${t.id} — ${t.title} [${t.status}/${t.priority}] due ${t.dueDate ?? '—'} → ${assignee}`;
        taskList.appendChild(li);
    });
}
document.getElementById('search-tasks-btn').addEventListener('click', searchTasks);

async function searchTasks() {
    const params = new URLSearchParams();
    const fields = {
        projectId:  document.getElementById('search-projectId').value,
        title:      document.getElementById('search-title').value,
        status:     document.getElementById('search-status').value,
        priority:   document.getElementById('search-priority').value,
        assigneeId: document.getElementById('search-assigneeId').value,
        dueAfter:   document.getElementById('search-dueAfter').value,
        dueBefore:  document.getElementById('search-dueBefore').value
    };
    // append only the filters that have a value (empty = omit)
    Object.entries(fields).forEach(([key, value]) => {
        if (value) params.append(key, value);
    });

    const res = await authFetch('/api/tasks/search?' + params.toString());
    if (!res.ok) { taskError.textContent = 'Search failed'; return; }
    const page = await res.json();
    const list = document.getElementById('search-list');
    list.innerHTML = '';
    page.content.forEach(t => {
        const li = document.createElement('li');
        const assignee = t.assigneeUsername ?? 'unassigned';
        li.textContent = `#${t.id} — ${t.title} [${t.status}/${t.priority}] due ${t.dueDate ?? '—'} → ${assignee}`;
        list.appendChild(li);
    });
}

// ---------- Attachments ----------
const attachError = document.getElementById('attach-error');
document.getElementById('attach-upload-btn').addEventListener('click', uploadAttachment);
document.getElementById('attach-list-btn').addEventListener('click', loadAttachments);

async function uploadAttachment() {
    attachError.textContent = '';
    const taskId = document.getElementById('attach-taskId').value;
    const fileInput = document.getElementById('attach-file');
    if (!taskId) { attachError.textContent = 'Enter a task id'; return; }
    if (!fileInput.files.length) { attachError.textContent = 'Choose a file first'; return; }

    const fd = new FormData();
    fd.append('file', fileInput.files[0]);     // browser sets multipart Content-Type automatically

    const res = await authFetch(`/api/tasks/${taskId}/attachments`, { method: 'POST', body: fd });
    if (res.ok) {
        fileInput.value = '';
        await loadAttachments();
    } else {
        attachError.textContent = 'Upload failed: ' + JSON.stringify(await res.json());
    }
}

async function loadAttachments() {
    attachError.textContent = '';
    const taskId = document.getElementById('attach-taskId').value;
    if (!taskId) { attachError.textContent = 'Enter a task id'; return; }

    const res = await authFetch(`/api/tasks/${taskId}/attachments`);
    if (!res.ok) { attachError.textContent = 'Could not load attachments'; return; }
    const items = await res.json();
    const list = document.getElementById('attach-list');
    list.innerHTML = '';
    items.forEach(a => {
        const li = document.createElement('li');
        li.className = 'attach-row';
        const info = document.createElement('span');
        info.textContent = `#${a.id} — ${a.fileName} (${formatSize(a.fileSize)})`;
        const btn = document.createElement('button');
        btn.className = 'btn-secondary';
        btn.textContent = 'Download';
        btn.addEventListener('click', () => downloadAttachment(a.id, a.fileName));
        li.appendChild(info);
        li.appendChild(btn);
        list.appendChild(li);
    });
}

// download needs the auth header, so we fetch the bytes and trigger a save via a blob URL
async function downloadAttachment(id, fileName) {
    const res = await authFetch(`/api/attachments/${id}`);
    if (!res.ok) { attachError.textContent = 'Download failed'; return; }
    const blob = await res.blob();
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = fileName;
    document.body.appendChild(a);
    a.click();
    a.remove();
    URL.revokeObjectURL(url);
}

function formatSize(bytes) {
    if (bytes < 1024) return bytes + ' B';
    if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB';
    return (bytes / (1024 * 1024)).toFixed(1) + ' MB';
}

// ---------- Edit Task ----------
const editError = document.getElementById('edit-error');
document.getElementById('edit-load-btn').addEventListener('click', loadTaskForEdit);
document.getElementById('edit-task-form').addEventListener('submit', updateTask);

// fetch the task and fill the form
async function loadTaskForEdit() {
    editError.style.color = '';
    editError.textContent = '';
    const id = document.getElementById('edit-taskId').value;
    if (!id) { editError.textContent = 'Enter a task id'; return; }

    const res = await authFetch(`/api/tasks/${id}`);
    if (!res.ok) { editError.textContent = 'Task not found'; return; }
    const t = await res.json();
    document.getElementById('edit-title').value       = t.title ?? '';
    document.getElementById('edit-description').value = t.description ?? '';
    document.getElementById('edit-status').value      = t.status;
    document.getElementById('edit-priority').value    = t.priority;
    document.getElementById('edit-dueDate').value     = t.dueDate ?? '';
    document.getElementById('edit-assigneeId').value  = t.assigneeId ?? '';
}

// PUT the updated values
async function updateTask(e) {
    e.preventDefault();
    editError.style.color = '';
    editError.textContent = '';
    const id = document.getElementById('edit-taskId').value;
    if (!id) { editError.textContent = 'Enter a task id and click Load first'; return; }

    const assigneeRaw = document.getElementById('edit-assigneeId').value;
    const dueRaw      = document.getElementById('edit-dueDate').value;
    const body = {
        title:       document.getElementById('edit-title').value,
        description: document.getElementById('edit-description').value,
        status:      document.getElementById('edit-status').value,
        priority:    document.getElementById('edit-priority').value,
        dueDate:     dueRaw || null,
        assigneeId:  assigneeRaw ? Number(assigneeRaw) : null
    };
    const res = await authFetch(`/api/tasks/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body)
    });
    if (res.ok) {
        editError.style.color = '#16a34a';   // green for success
        editError.textContent = 'Saved ✓';
    } else {
        editError.textContent = 'Update failed: ' + JSON.stringify(await res.json());
    }
}

// ---------- On load: restore session if still valid ----------
if (authHeader) {
    fetch('/api/auth/me', { headers: { 'Authorization': authHeader } })
        .then(res => res.ok ? res.json() : Promise.reject())
        .then(data => showApp(data.username))
        .catch(() => { authHeader = null; sessionStorage.removeItem('authHeader'); showLogin(); });
} else {
    showLogin();
}