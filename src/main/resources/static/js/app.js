// ---------- helper functions used by all pages ----------
function getUser() {
  return JSON.parse(localStorage.getItem('user') || 'null');
}

function logout() {
  localStorage.removeItem('user');
  window.location.href = 'login.html';
}

function requireLogin() {
  const user = getUser();
  if (!user) window.location.href = 'login.html';
  return user;
}

async function api(path, options = {}) {
  const res = await fetch('/api' + path, {
    headers: { 'Content-Type': 'application/json' },
    ...options
  });
  const text = await res.text();
  const data = text ? JSON.parse(text) : null;
  if (!res.ok) throw new Error(data && data.message ? data.message : 'Something went wrong');
  return data;
}

function showMessage(text, type = 'danger') {
  const box = document.getElementById('message');
  box.className = 'alert alert-' + type;
  box.textContent = text;
}

function renderNavbar() {
  const user = getUser();
  const adminLink = user && user.role === 'admin'
    ? '<a class="nav-link" href="admin.html">All Bookings</a>' : '';
  document.getElementById('navbar').innerHTML = `
    <nav class="navbar navbar-expand navbar-dark bg-dark px-3">
      <a class="navbar-brand" href="movies.html">Movie Tickets</a>
      <div class="navbar-nav me-auto">
        <a class="nav-link" href="movies.html">Movies</a>
        <a class="nav-link" href="bookings.html">My Bookings</a>
        ${adminLink}
      </div>
      <span class="navbar-text me-3">${user ? user.name : ''}</span>
      <button class="btn btn-outline-light btn-sm" onclick="logout()">Logout</button>
    </nav>`;
}
