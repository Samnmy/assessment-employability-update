const API_URL = '/api';
const AUTH_URL = '/api/auth';
let token = localStorage.getItem('jwt_token');

// Toggle password visibility
function togglePassword(inputId) {
    const input = document.getElementById(inputId);
    const toggle = input.nextElementSibling;
    
    if (input.type === 'password') {
        input.type = 'text';
        toggle.textContent = '🙈';
    } else {
        input.type = 'password';
        toggle.textContent = '👁️';
    }
}

document.addEventListener('DOMContentLoaded', () => {
    if (token) {
        showApp();
    } else {
        showAuth('login');
    }

    // Auth Forms
    document.getElementById('login-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        const user = document.getElementById('login-user').value;
        const pass = document.getElementById('login-pass').value;
        await login(user, pass);
    });

    document.getElementById('register-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        const user = document.getElementById('reg-user').value;
        const email = document.getElementById('reg-email').value;
        const pass = document.getElementById('reg-pass').value;
        await register(user, email, pass);
    });

    // App Forms
    document.getElementById('project-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        const name = document.getElementById('p-name').value;
        await createProject(name);
        e.target.reset();
    });

    document.getElementById('task-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        const projectId = document.getElementById('t-project-id').value;
        const title = document.getElementById('t-title').value;
        await createTask(projectId, title);
        document.getElementById('t-title').value = '';
    });
});

async function api(endpoint, method = 'GET', body = null) {
    const headers = { 'Content-Type': 'application/json' };
    if (token) headers['Authorization'] = `Bearer ${token}`;

    const opts = { method, headers };
    if (body) opts.body = JSON.stringify(body);

    try {
        const res = await fetch(endpoint, opts);
        if (res.status === 401 || res.status === 403) {
            logout();
            return null;
        }
        if (!res.ok) {
            throw new Error(`HTTP error! status: ${res.status}`);
        }
        return res.json();
    } catch (error) {
        console.error('API Error:', error);
        throw error;
    }
}

/* Auth Functions */
async function login(username, password) {
    try {
        const res = await fetch(`${AUTH_URL}/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, password })
        });
        
        if (!res.ok) {
            alert('Login failed: Invalid credentials');
            return;
        }
        
        const data = await res.json();
        if (data.token) {
            token = data.token;
            localStorage.setItem('jwt_token', token);
            localStorage.setItem('username', username);
            showApp();
        } else {
            alert('Login failed: No token received');
        }
    } catch (error) {
        console.error('Login error:', error);
        alert('Login failed: ' + error.message);
    }
}

async function register(username, email, password) {
    try {
        const res = await fetch(`${AUTH_URL}/register`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, email, password })
        });
        
        if (res.ok) {
            alert('Registered successfully! Please login.');
            localStorage.setItem('username', username);
            showAuth('login');
        } else {
            const errorText = await res.text();
            alert('Registration failed: ' + (errorText || 'Username may already exist'));
        }
    } catch (error) {
        console.error('Registration error:', error);
        alert('Registration failed: ' + error.message);
    }
}

function logout() {
    token = null;
    localStorage.removeItem('jwt_token');
    localStorage.removeItem('username');
    document.getElementById('app-section').classList.add('hidden');
    document.getElementById('auth-section').classList.remove('hidden');
}

function showAuth(type) {
    document.getElementById('auth-section').classList.remove('hidden');
    document.getElementById('app-section').classList.add('hidden');
    
    // Update tab active states
    const tabs = document.querySelectorAll('.tab');
    tabs.forEach(tab => tab.classList.remove('active'));
    
    if (type === 'login') {
        document.getElementById('login-form').classList.remove('hidden');
        document.getElementById('register-form').classList.add('hidden');
        tabs[0].classList.add('active'); // Activate Login tab
    } else {
        document.getElementById('login-form').classList.add('hidden');
        document.getElementById('register-form').classList.remove('hidden');
        tabs[1].classList.add('active'); // Activate Register tab
    }
}

function showApp() {
    document.getElementById('auth-section').classList.add('hidden');
    document.getElementById('app-section').classList.remove('hidden');
    
    // Update header with username
    const username = localStorage.getItem('username');
    if (username) {
        document.querySelector('.logo-small').textContent = username;
    }
    
    loadProjects();
}

/* Project Functions */
async function createProject(name) {
    await api(`${API_URL}/projects`, 'POST', { name });
    loadProjects();
}

async function loadProjects() {
    try {
        const projects = await api(`${API_URL}/projects`);
        const list = document.getElementById('project-list');
        list.innerHTML = '';
        
        if (!projects || projects.length === 0) {
            list.innerHTML = '<p style="text-align: center; color: #666;">No projects yet. Create one above!</p>';
            return;
        }
        
        projects.forEach(p => {
            const div = document.createElement('div');
            div.className = 'item';
            div.innerHTML = `
                <div class="item-content">
                    <h3>${p.name} <span class="badge badge-${p.status}">${p.status}</span></h3>
                </div>
                <button class="btn secondary" onclick="viewTasks('${p.id}', '${p.name}', '${p.status}')">Manage</button>
            `;
            list.appendChild(div);
        });
    } catch (error) {
        console.error('Load projects error:', error);
    }
}

function viewTasks(id, name, status) {
    document.getElementById('task-section').classList.remove('hidden');
    document.getElementById('current-project-name').innerText = name;
    document.getElementById('t-project-id').value = id;
    document.getElementById('project-status-badge').innerText = status;
    document.getElementById('project-status-badge').className = `badge badge-${status}`;

    // Show activate button only if DRAFT
    if (status === 'DRAFT') {
        document.getElementById('activate-btn').classList.remove('hidden');
        document.getElementById('activate-btn').onclick = () => activateProject(id);
    } else {
        document.getElementById('activate-btn').classList.add('hidden');
    }

    loadTasks(id);
    document.getElementById('task-section').scrollIntoView({ behavior: 'smooth' });
}

function closeTasks() {
    document.getElementById('task-section').classList.add('hidden');
}

async function activateProject(id) {
    if (!id) id = document.getElementById('t-project-id').value;
    try {
        await api(`${API_URL}/projects/${id}/activate`, 'PATCH');
        loadProjects(); // refresh list
        // Update current view if open
        const name = document.getElementById('current-project-name').innerText;
        viewTasks(id, name, 'ACTIVE');
    } catch (e) {
        alert('Could not activate project. Ensure you have active tasks.');
    }
}

/* Task Functions */
async function createTask(projectId, title) {
    await api(`${API_URL}/projects/${projectId}/tasks`, 'POST', { title });
    loadTasks(projectId);
}

async function loadTasks(projectId) {
    try {
        const tasks = await api(`${API_URL}/projects/${projectId}/tasks`);
        const list = document.getElementById('task-list');
        list.innerHTML = '';
        
        if (!tasks || tasks.length === 0) {
            list.innerHTML = '<p style="text-align: center; color: #666;">No tasks yet. Add one above!</p>';
            return;
        }
        
        tasks.forEach(t => {
            const div = document.createElement('div');
            div.className = 'item';
            const completedClass = t.completed ? 'completed' : '';
            const btn = !t.completed
                ? `<button class="btn primary" onclick="completeTask('${t.id}', '${projectId}')">Done</button>`
                : `<span class="badge badge-ACTIVE">Completed</span>`;

            div.innerHTML = `
                <div class="item-content ${completedClass}">
                    <h3>${t.title}</h3>
                </div>
                ${btn}
            `;
            list.appendChild(div);
        });
    } catch (error) {
        console.error('Load tasks error:', error);
    }
}

async function completeTask(id, projectId) {
    await api(`${API_URL}/tasks/${id}/complete`, 'PATCH');
    loadTasks(projectId);
}
