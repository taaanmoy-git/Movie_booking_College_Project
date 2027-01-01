// ---------- helper functions used by all pages ----------
function getUser() {
    return JSON.parse(localStorage.getItem('user') || 'null');
}

function logout() {
    localStorage.removeItem('user');
    window.location.href = 'login.html';
}

function requireLogin() {
    let user = getUser();
    // Test data start
    // if (user == null) {
    //     user = {name: 'admin', email: 'admin@movie.com', role: 'ADMIN'};
    //     localStorage.setItem('user', JSON.stringify(user));
    // }
    // Test Data end------
    if (!user) window.location.href = 'login.html';
    return user;
}

async function api(path, options = {}) {
    const res = await fetch('/api' + path, {
        headers: {'Content-Type': 'application/json'},
        // Spread operator copies all properties from the options object.
        ...options
        // Alternatively, without using the spread operator,
        // we can manually specify the properties as shown below:
        // method: options.method || 'GET',
        // body: options.body
        // If method is not provided, GET will be used by default.
        // If body is not provided, it will be undefined.
    });
    const contentType = res.headers.get('Content-Type');
    const text = await res.text();
    const data = contentType && contentType.includes('application/json') ? JSON.parse(text) : null;
    if (!res.ok) {
        const errorMessage = data?.message || data?.error || 'Something went wrong';
        throw new Error(errorMessage);
    }
    return data;
}

function showMessage(text, type = 'danger') {
    const box = document.getElementById('message');
    box.className = 'alert alert-' + type;
    box.textContent = text;
}

function renderNavbar() {
    const user = getUser();
    const navbar = document.getElementById('navbar');
    if (!navbar) {
        console.error("Navbar rendering failed: Element 'navbar' not found.");
        return;
    }
    const isAdmin = user?.role?.trim().toUpperCase() === 'ADMIN';
    navbar.innerHTML = `
        <nav class="navbar navbar-expand-sm bg-dark navbar-dark px-4 py-2 shadow-sm">
            <!-- Brand Logo -->
            <div class="navbar-brand d-flex align-items-center gap-2 me-4">
                <img src="/favicon.ico" alt="ShowTime" width="32" height="32">
                <span class="fw-bold fs-4">Show<span class="text-success">Time</span></span>
            </div>
            <!-- Navigation Links -->
            <div class="navbar-nav me-auto gap-2">
                <a class="nav-link" href="home.html">Home</a>
                <a class="nav-link" href="movies.html">Movies</a>
                <a class="nav-link" href="bookings.html">My Bookings</a>
                <a class="nav-link d-none" id="adminLink" href="admin.html">All Bookings</a>
                <a class="nav-link d-none" id="adminCanceledLink" href="admincanceled.html">All Cancelled Bookings</a>
            </div>
            <!-- User Details and Logout -->
            <div class="d-flex align-items-center gap-3">
                <span id="navbarUsername" class="navbar-text text-white fw-semibold"></span>
                <button class="btn btn-outline-light btn-sm px-3" onclick="logout()">Logout</button>
            </div>
        </nav>`;
    document.getElementById('navbarUsername').textContent = (user?.name ?? '').split(' ')
        .map(word => word.charAt(0).toUpperCase() + word.slice(1))
        .join(' ');
    document.getElementById('adminLink').classList.toggle('d-none', !isAdmin);
    document.getElementById('adminCanceledLink').classList.toggle('d-none', !isAdmin);
}

// Website Favicon FOR ALL PAGE
function renderFavicon() {
    const link = document.createElement('link');
    link.rel = 'icon';
    link.type = 'image/x-icon';
    link.href = '/favicon.ico';
    document.head.appendChild(link);
}

// Automatically load favicon
renderFavicon();