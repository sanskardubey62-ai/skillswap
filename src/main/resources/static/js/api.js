const API_BASE = "";

function saveAuth(authData) {
    localStorage.setItem("token", authData.token);
    localStorage.setItem("user", JSON.stringify({
        id: authData.id,
        name: authData.name,
        email: authData.email,
        department: authData.department,
        role: authData.role
    }));
}

function getToken() {
    return localStorage.getItem("token");
}

function getUser() {
    const raw = localStorage.getItem("user");
    return raw ? JSON.parse(raw) : null;
}

function logout() {
    localStorage.removeItem("token");
    localStorage.removeItem("user");
    window.location.href = "/login.html";
}

function requireAuth() {
    if (!getToken() || !getUser()) {
        window.location.href = "/login.html";
        return false;
    }
    return true;
}

async function apiRequest(endpoint, method = "GET", body = null, authRequired = true) {
    const headers = { "Content-Type": "application/json" };
    if (authRequired) {
        const token = getToken();
        if (token) {
            headers["Authorization"] = "Bearer " + token;
        }
    }

    const options = { method, headers };
    if (body !== null) {
        options.body = JSON.stringify(body);
    }

    const response = await fetch(API_BASE + endpoint, options);

    if (response.status === 401 || (response.status === 403 && authRequired)) {
        logout();
        throw new Error("Session expired. Please login again.");
    }

    const text = await response.text();
    let data;
    try {
        data = text ? JSON.parse(text) : null;
    } catch {
        data = text;
    }

    if (!response.ok) {
        throw new Error(typeof data === "string" ? data : (data?.message || "Request failed"));
    }

    return data;
}

function renderNavbar(activePage) {
    const user = getUser();
    const nav = document.getElementById("navbar");
    if (!nav) return;

    if (!user) {
        nav.innerHTML = `
            <a href="/index.html" class="brand">SkillSwap</a>
            <div class="nav-links">
                <a href="/index.html" class="${activePage === 'home' ? 'active' : ''}">Home</a>
                <a href="/login.html" class="${activePage === 'login' ? 'active' : ''}">Login</a>
                <a href="/register.html" class="${activePage === 'register' ? 'active' : ''}">Register</a>
            </div>
        `;
        return;
    }

    nav.innerHTML = `
        <a href="/dashboard.html" class="brand">SkillSwap</a>
        <div class="nav-links">
            <a href="/dashboard.html" class="${activePage === 'dashboard' ? 'active' : ''}">Dashboard</a>
            <a href="/profile.html" class="${activePage === 'profile' ? 'active' : ''}">Profile</a>
            <a href="/skills.html" class="${activePage === 'skills' ? 'active' : ''}">Skills</a>
            <a href="/search.html" class="${activePage === 'search' ? 'active' : ''}">Search</a>
            <a href="/recommendations.html" class="${activePage === 'recommendations' ? 'active' : ''}">AI Match</a>
            <a href="/requests.html" class="${activePage === 'requests' ? 'active' : ''}">Requests</a>
            <a href="/feedback.html" class="${activePage === 'feedback' ? 'active' : ''}">Feedback</a>
            ${user.role === 'ADMIN' ? `<a href="/admin.html" class="${activePage === 'admin' ? 'active' : ''}">Admin</a>` : ''}
            <button onclick="logout()" class="btn btn-danger" style="padding:6px 12px;">Logout</button>
        </div>
    `;
}