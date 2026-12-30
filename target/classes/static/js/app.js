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
    // // Test data only - remove after testing
    // // Test data start
    // if (user == null) {
    //     user = {
    //         name: 'Tanmoy Saha',
    //         email: 'tanmoy@movie.com',
    //         role: 'USER'
    //     };
    //     localStorage.setItem('user', JSON.stringify(user));
    // }
    // // Test Data end------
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
        //
        // If method is not provided, GET will be used by default.
        // If body is not provided, it will be undefined.
        // Use either ...options or the manual approach.
    });
    const contentType = res.headers.get('Content-Type');
    const text = await res.text();
    const data = contentType && contentType.includes('application/json') ? JSON.parse(text) : null;
    if (!res.ok) {
        const errorMessage = data && data.message ? data.message : 'Something went wrong';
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
        <nav class="navbar navbar-expand navbar-dark bg-dark px-3">
            <a class="navbar-brand" href="movies.html">Movie Tickets</a>
            <div class="navbar-nav me-auto">
                <a class="nav-link" href="movies.html">Movies</a>
                <a class="nav-link" href="bookings.html">My Bookings</a>
                <a class="nav-link d-none" id="adminLink" href="admin.html">All Bookings</a>
            </div>
            <span id="navbarUsername" class="navbar-text me-3"></span>
            <button class="btn btn-outline-light btn-sm" onclick="logout()">
                Logout
            </button>
        </nav>`;

    document.getElementById('navbarUsername').textContent = user?.name ?? '';
    document.getElementById('adminLink').classList.toggle('d-none', !isAdmin);
}