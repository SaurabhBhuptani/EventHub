/**
 * Reusable Material 3 Top Navigation Bar & Role-Based Session Guard.
 */
async function initNavbar(requiredRole = null) {
    const root = getRelativeRoot();
    let user = null;

    try {
        user = await apiFetch('/auth/me', { skipAuthRedirect: requiredRole === null });
    } catch {
        if (requiredRole !== null) {
            window.location.href = root + 'login.html';
            return null;
        }
    }

    if (requiredRole && user && user.role !== requiredRole) {
        window.location.href = user.role === 'ORGANIZER'
            ? root + 'organizer/dashboard.html'
            : root + 'attendee/dashboard.html';
        return null;
    }

    const navContainer = document.getElementById('navbar-container');
    if (navContainer) {
        navContainer.innerHTML = buildNavbarHtml(user, root);
        const logoutBtn = document.getElementById('logoutBtn');
        if (logoutBtn) {
            logoutBtn.addEventListener('click', async () => {
                await apiFetch('/auth/logout', { method: 'POST', skipAuthRedirect: true });
                window.location.href = root + 'login.html';
            });
        }
    }

    return user;
}

function buildNavbarHtml(user, root) {
    const homeHref = !user
        ? root + 'login.html'
        : user.role === 'ORGANIZER'
            ? root + 'organizer/dashboard.html'
            : root + 'attendee/dashboard.html';

    let linksHtml = '';
    if (user && user.role === 'ATTENDEE') {
        linksHtml = `
            <li class="nav-item">
                <a class="nav-link fw-semibold" href="${root}attendee/dashboard.html">Dashboard</a>
            </li>
            <li class="nav-item">
                <a class="nav-link fw-semibold" href="${root}attendee/profile.html">My Profile &amp; UID</a>
            </li>
        `;
    } else if (user && user.role === 'ORGANIZER') {
        linksHtml = `
            <li class="nav-item">
                <a class="nav-link fw-semibold" href="${root}organizer/dashboard.html">My Events</a>
            </li>
            <li class="nav-item">
                <a class="nav-link fw-semibold" href="${root}organizer/event-form.html">+ Create Event</a>
            </li>
            <li class="nav-item">
                <a class="nav-link fw-semibold" href="${root}organizer/profile.html">My Profile</a>
            </li>
        `;
    }

    const rightHtml = user
        ? `
            <div class="d-flex align-items-center gap-2">
                <span class="m3-chip m3-chip-lavender">${escapeHtml(user.name)} (${escapeHtml(user.role)})</span>
                <button id="logoutBtn" class="btn btn-sm btn-m3-outlined">Log Out</button>
            </div>
        `
        : `
            <div class="d-flex gap-2">
                <a href="${root}login.html" class="btn btn-sm btn-m3-outlined">Log In</a>
                <a href="${root}signup.html" class="btn btn-sm btn-m3-primary">Sign Up</a>
            </div>
        `;

    return `
        <nav class="navbar navbar-expand-lg m3-navbar sticky-top">
            <div class="container">
                <a class="navbar-brand m3-brand" href="${homeHref}">
                    <span class="m3-brand-badge">E</span>
                    <span>EventHub</span>
                </a>
                <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#ehNav">
                    <span class="navbar-toggler-icon"></span>
                </button>
                <div class="collapse navbar-collapse" id="ehNav">
                    <ul class="navbar-nav me-auto mb-2 mb-lg-0 ms-lg-3">
                        ${linksHtml}
                    </ul>
                    ${rightHtml}
                </div>
            </div>
        </nav>
    `;
}
