// Config
const API_URL = 'http://localhost:8080/api';
let currentUser = null;
let currentNote = null;
let notes = [];
let isEditMode = false;

// Init
document.addEventListener('DOMContentLoaded', init);

function init() {
    console.log('App started');
    hideLoading();
    checkAuth();
    setupEvents();
}

function setupEvents() {
    // Tabs
    document.getElementById('login-tab').addEventListener('click', () => showTab('login'));
    document.getElementById('register-tab').addEventListener('click', () => showTab('register'));
    
    // Forms
    document.getElementById('login-form').addEventListener('submit', handleLogin);
    document.getElementById('register-form').addEventListener('submit', handleRegister);
    document.getElementById('note-form').addEventListener('submit', handleSaveNote);
    
    // Buttons
    document.getElementById('logout-btn').addEventListener('click', logout);
    document.getElementById('new-note-btn').addEventListener('click', showCreateNoteModal);
    document.getElementById('edit-note-btn').addEventListener('click', editNote);
    document.getElementById('delete-note-btn').addEventListener('click', deleteNote);
    document.getElementById('view-users-btn').addEventListener('click', showUsersModal);
    
    // Modal close
    document.getElementById('close-note-modal').addEventListener('click', () => closeModal('note-modal'));
    document.getElementById('cancel-note-btn').addEventListener('click', () => closeModal('note-modal'));
    document.getElementById('close-users-modal').addEventListener('click', () => closeModal('users-modal'));
    document.getElementById('close-user-notes-modal').addEventListener('click', () => closeModal('user-notes-modal'));
}

// Auth
function checkAuth() {
    const token = localStorage.getItem('token');
    const userEmail = localStorage.getItem('userEmail');
    const userRoles = localStorage.getItem('userRoles');
    
    if (token && userEmail) {
        currentUser = {
            email: userEmail,
            roles: userRoles ? JSON.parse(userRoles) : [],
            token: token
        };
        showNotesScreen();
    } else {
        showAuthScreen();
    }
}

function showTab(tab) {
    console.log('Showing tab:', tab);
    
    // Update tabs
    document.getElementById('login-tab').classList.remove('active');
    document.getElementById('register-tab').classList.remove('active');
    document.getElementById(tab + '-tab').classList.add('active');
    
    // Update forms
    document.getElementById('login-form').classList.remove('active');
    document.getElementById('register-form').classList.remove('active');
    document.getElementById(tab + '-form').classList.add('active');
}

async function handleLogin(e) {
    e.preventDefault();
    console.log('Login attempt');
    
    const email = document.getElementById('login-email').value;
    const password = document.getElementById('login-password').value;
    
    showLoading();
    hideError('login-error');
    
    try {
        const response = await fetch(API_URL + '/auth/login', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ email, password })
        });
        
        if (!response.ok) throw new Error('Credenciales incorrectas');
        
        const data = await response.json();
        const tokenParts = data.accessToken.split('.');
        const tokenPayload = JSON.parse(atob(tokenParts[1]));
        
        localStorage.setItem('token', data.accessToken);
        localStorage.setItem('userEmail', email);
        localStorage.setItem('userRoles', JSON.stringify(tokenPayload.roles || []));
        
        currentUser = {
            email: email,
            roles: tokenPayload.roles || [],
            token: data.accessToken
        };
        
        showNotesScreen();
    } catch (error) {
        showError('login-error', error.message);
    } finally {
        hideLoading();
    }
}

async function handleRegister(e) {
    e.preventDefault();
    console.log('Register attempt');
    
    const email = document.getElementById('register-email').value;
    const password = document.getElementById('register-password').value;
    const admin = document.getElementById('register-admin').checked;
    
    showLoading();
    hideError('register-error');
    
    try {
        const response = await fetch(API_URL + '/auth/register', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ email, password, admin })
        });
        
        if (!response.ok) {
            const error = await response.json();
            throw new Error(error.message || 'Error al registrarse');
        }
        
        // Auto-fill login
        document.getElementById('login-email').value = email;
        document.getElementById('login-password').value = password;
        showTab('login');
        showError('login-error', '✅ Registro exitoso! Inicia sesión');
        setTimeout(() => hideError('login-error'), 3000);
    } catch (error) {
        showError('register-error', error.message);
    } finally {
        hideLoading();
    }
}

function logout() {
    localStorage.clear();
    currentUser = null;
    currentNote = null;
    notes = [];
    showAuthScreen();
}

// Screens
function showAuthScreen() {
    document.getElementById('auth-screen').classList.add('active');
    document.getElementById('notes-screen').classList.remove('active');
}

function showNotesScreen() {
    document.getElementById('auth-screen').classList.remove('active');
    document.getElementById('notes-screen').classList.add('active');
    
    document.getElementById('user-email').textContent = currentUser.email;
    
    const isAdmin = currentUser.roles.includes('ROLE_ADMIN');
    const roleBadge = document.getElementById('user-role');
    roleBadge.textContent = isAdmin ? 'ADMIN' : 'USER';
    roleBadge.className = 'role-badge' + (isAdmin ? ' admin' : '');
    
    if (isAdmin) {
        document.getElementById('admin-section').classList.remove('hidden');
    }
    
    loadNotes();
}

// Notes
async function loadNotes() {
    showLoading();
    
    try {
        const response = await fetch(API_URL + '/notes', {
            headers: { 'Authorization': 'Bearer ' + currentUser.token }
        });
        
        if (!response.ok) {
            if (response.status === 401) {
                logout();
                return;
            }
            throw new Error('Error al cargar notas');
        }
        
        notes = await response.json();
        renderNotesList();
    } catch (error) {
        console.error('Error:', error);
    } finally {
        hideLoading();
    }
}

function renderNotesList() {
    const notesList = document.getElementById('notes-list');
    
    if (notes.length === 0) {
        notesList.innerHTML = '<p class="empty-notes">No tienes notas aún</p>';
        return;
    }
    
    notesList.innerHTML = notes.map(note => `
        <div class="note-item ${currentNote && currentNote.id === note.id ? 'active' : ''}" data-id="${note.id}">
            <div class="note-item-title">${escapeHtml(note.title)}</div>
            <div class="note-item-preview">${escapeHtml(note.content.substring(0, 50))}...</div>
            <div class="note-item-date">${formatDate(note.createdAt)}</div>
        </div>
    `).join('');
    
    // Add click listeners
    notesList.querySelectorAll('.note-item').forEach(item => {
        item.addEventListener('click', () => {
            const noteId = parseInt(item.getAttribute('data-id'));
            selectNote(noteId);
        });
    });
}

function selectNote(noteId) {
    currentNote = notes.find(n => n.id === noteId);
    if (!currentNote) return;
    
    document.getElementById('empty-state').classList.add('hidden');
    document.getElementById('note-content').classList.remove('hidden');
    
    document.getElementById('note-title').textContent = currentNote.title;
    document.getElementById('note-body').textContent = currentNote.content;
    document.getElementById('note-created').textContent = 'Creada: ' + formatDate(currentNote.createdAt);
    document.getElementById('note-updated').textContent = currentNote.updatedAt 
        ? 'Actualizada: ' + formatDate(currentNote.updatedAt) : '';
    
    renderNotesList();
}

function showCreateNoteModal() {
    isEditMode = false;
    document.getElementById('modal-title').textContent = 'Nueva Nota';
    document.getElementById('note-form-title').value = '';
    document.getElementById('note-form-content').value = '';
    openModal('note-modal');
}

function editNote() {
    if (!currentNote) return;
    
    isEditMode = true;
    document.getElementById('modal-title').textContent = 'Editar Nota';
    document.getElementById('note-form-title').value = currentNote.title;
    document.getElementById('note-form-content').value = currentNote.content;
    openModal('note-modal');
}

async function handleSaveNote(e) {
    e.preventDefault();
    
    const title = document.getElementById('note-form-title').value;
    const content = document.getElementById('note-form-content').value;
    
    showLoading();
    
    try {
        const url = isEditMode ? API_URL + '/notes/' + currentNote.id : API_URL + '/notes';
        const method = isEditMode ? 'PUT' : 'POST';
        
        const response = await fetch(url, {
            method: method,
            headers: {
                'Content-Type': 'application/json',
                'Authorization': 'Bearer ' + currentUser.token
            },
            body: JSON.stringify({ title, content })
        });
        
        if (!response.ok) throw new Error('Error al guardar nota');
        
        closeModal('note-modal');
        await loadNotes();
        
        if (isEditMode && currentNote) {
            selectNote(currentNote.id);
        }
    } catch (error) {
        console.error('Error:', error);
    } finally {
        hideLoading();
    }
}

async function deleteNote() {
    if (!currentNote) return;
    
    if (!currentUser.roles.includes('ROLE_ADMIN')) {
        alert('Solo los administradores pueden eliminar notas');
        return;
    }
    
    if (!confirm('¿Estás seguro de que quieres eliminar esta nota?')) return;
    
    showLoading();
    
    try {
        const response = await fetch(API_URL + '/notes/' + currentNote.id, {
            method: 'DELETE',
            headers: { 'Authorization': 'Bearer ' + currentUser.token }
        });
        
        if (!response.ok) throw new Error('Error al eliminar nota');
        
        currentNote = null;
        document.getElementById('empty-state').classList.remove('hidden');
        document.getElementById('note-content').classList.add('hidden');
        
        await loadNotes();
    } catch (error) {
        console.error('Error:', error);
    } finally {
        hideLoading();
    }
}

// Admin
async function showUsersModal() {
    openModal('users-modal');
    showLoading();
    
    try {
        const response = await fetch(API_URL + '/admin/users', {
            headers: { 'Authorization': 'Bearer ' + currentUser.token }
        });
        
        if (!response.ok) throw new Error('Error al cargar usuarios');
        
        const users = await response.json();
        renderUsersList(users);
    } catch (error) {
        console.error('Error:', error);
        closeModal('users-modal');
    } finally {
        hideLoading();
    }
}

function renderUsersList(users) {
    const usersList = document.getElementById('users-list');
    
    usersList.innerHTML = users.map(user => `
        <div class="user-card">
            <div class="user-info-card">
                <div class="user-email">${escapeHtml(user.email)}</div>
                <div class="user-roles">
                    ${user.roles.map(role => `
                        <span class="user-role-badge ${role === 'ROLE_ADMIN' ? 'admin' : ''}">
                            ${role.replace('ROLE_', '')}
                        </span>
                    `).join('')}
                </div>
            </div>
            <div class="user-card-actions">
                <button class="btn btn-secondary btn-sm view-user-notes-btn" data-user-id="${user.id}" data-user-email="${escapeHtml(user.email)}">
                    Ver Notas
                </button>
            </div>
        </div>
    `).join('');
    
    // Add event listeners to view notes buttons
    usersList.querySelectorAll('.view-user-notes-btn').forEach(btn => {
        btn.addEventListener('click', function() {
            const userId = parseInt(this.getAttribute('data-user-id'));
            const userEmail = this.getAttribute('data-user-email');
            viewUserNotes(userId, userEmail);
        });
    });
}

async function viewUserNotes(userId, userEmail) {
    document.getElementById('user-notes-title').textContent = `Notas de ${userEmail}`;
    openModal('user-notes-modal');
    showLoading();
    
    try {
        const response = await fetch(API_URL + '/admin/users/' + userId + '/notes', {
            headers: { 'Authorization': 'Bearer ' + currentUser.token }
        });
        
        if (!response.ok) throw new Error('Error al cargar notas del usuario');
        
        const notes = await response.json();
        renderUserNotesList(notes, userId);
    } catch (error) {
        console.error('Error:', error);
        closeModal('user-notes-modal');
    } finally {
        hideLoading();
    }
}

function renderUserNotesList(notes, userId) {
    const notesList = document.getElementById('user-notes-list');
    
    if (notes.length === 0) {
        notesList.innerHTML = '<p class="empty-user-notes">Este usuario no tiene notas</p>';
        return;
    }
    
    notesList.innerHTML = notes.map(note => `
        <div class="user-note-card">
            <div class="user-note-card-header">
                <div class="user-note-card-title">${escapeHtml(note.title)}</div>
                <button class="btn btn-icon btn-danger btn-sm delete-user-note-btn" data-note-id="${note.id}" data-user-id="${userId}">
                    🗑️
                </button>
            </div>
            <div class="user-note-card-content">${escapeHtml(note.content)}</div>
            <div class="user-note-card-meta">
                <span>Creada: ${formatDate(note.createdAt)}</span>
                ${note.updatedAt ? `<span>Actualizada: ${formatDate(note.updatedAt)}</span>` : ''}
            </div>
        </div>
    `).join('');
    
    // Add event listeners to delete buttons
    notesList.querySelectorAll('.delete-user-note-btn').forEach(btn => {
        btn.addEventListener('click', function() {
            const noteId = parseInt(this.getAttribute('data-note-id'));
            const userId = parseInt(this.getAttribute('data-user-id'));
            deleteUserNote(noteId, userId);
        });
    });
}

async function deleteUserNote(noteId, userId) {
    if (!confirm('¿Estás seguro de que quieres eliminar esta nota?')) return;
    
    showLoading();
    
    try {
        const response = await fetch(API_URL + '/notes/' + noteId, {
            method: 'DELETE',
            headers: { 'Authorization': 'Bearer ' + currentUser.token }
        });
        
        if (!response.ok) throw new Error('Error al eliminar nota');
        
        // Reload user notes
        const userEmail = document.getElementById('user-notes-title').textContent.replace('Notas de ', '');
        await viewUserNotes(userId, userEmail);
    } catch (error) {
        console.error('Error:', error);
        alert('Error al eliminar la nota');
    } finally {
        hideLoading();
    }
}

// Modals
function openModal(modalId) {
    document.getElementById(modalId).classList.add('active');
}

function closeModal(modalId) {
    document.getElementById(modalId).classList.remove('active');
}

// Utils
function showLoading() {
    document.getElementById('loading').classList.remove('hidden');
}

function hideLoading() {
    document.getElementById('loading').classList.add('hidden');
}

function showError(elementId, message) {
    const el = document.getElementById(elementId);
    el.textContent = message;
    el.classList.add('show');
}

function hideError(elementId) {
    document.getElementById(elementId).classList.remove('show');
}

function formatDate(dateString) {
    const date = new Date(dateString);
    return date.toLocaleDateString('es-ES', {
        year: 'numeric',
        month: 'long',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
    });
}

function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

// Close modal on outside click
window.addEventListener('click', (e) => {
    if (e.target.classList.contains('modal')) {
        e.target.classList.remove('active');
    }
});
