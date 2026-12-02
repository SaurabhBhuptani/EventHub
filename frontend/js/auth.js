/**
 * Handles Login, Sign-Up (Attendee & Organizer), and Attendee Profile UID display.
 */
document.addEventListener('DOMContentLoaded', async () => {
    const loginForm = document.getElementById('loginForm');
    const signupForm = document.getElementById('signupForm');
    const profileContainer = document.getElementById('profile-container');
    const orgProfileContainer = document.getElementById('organizer-profile-container');

    if (loginForm) {
        const current = await initNavbar(null);
        if (current) {
            redirectByRole(current.role);
            return;
        }

        loginForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            clearAlert('auth-alert');

            const email = document.getElementById('loginEmail').value.trim();
            const password = document.getElementById('loginPassword').value;

            try {
                const user = await apiFetch('/auth/login', {
                    method: 'POST',
                    skipAuthRedirect: true,
                    body: JSON.stringify({ email, password })
                });
                redirectByRole(user.role);
            } catch (err) {
                showAlert('auth-alert', err.message, 'danger');
            }
        });
    }

    if (signupForm) {
        const current = await initNavbar(null);
        if (current) {
            redirectByRole(current.role);
            return;
        }

        const attendeeFields = document.getElementById('attendeeFields');
        const organizerFields = document.getElementById('organizerFields');
        const roleRadios = document.querySelectorAll('input[name="role"]');

        roleRadios.forEach((radio) => {
            radio.addEventListener('change', () => {
                const isOrganizer = document.getElementById('roleOrganizer').checked;
                attendeeFields.classList.toggle('d-none', isOrganizer);
                organizerFields.classList.toggle('d-none', !isOrganizer);
            });
        });

        signupForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            clearAlert('auth-alert');

            const role = document.querySelector('input[name="role"]:checked').value;
            const payload = {
                role,
                name: document.getElementById('signupName').value.trim(),
                email: document.getElementById('signupEmail').value.trim(),
                password: document.getElementById('signupPassword').value,
                phone: document.getElementById('attendeePhone').value.trim(),
                organizationName: document.getElementById('organizationName').value.trim(),
                contactPhone: document.getElementById('contactPhone').value.trim()
            };

            try {
                const user = await apiFetch('/auth/signup', {
                    method: 'POST',
                    skipAuthRedirect: true,
                    body: JSON.stringify(payload)
                });
                redirectByRole(user.role);
            } catch (err) {
                showAlert('auth-alert', err.message, 'danger');
            }
        });
    }

    if (profileContainer) {
        const user = await initNavbar('ATTENDEE');
        if (!user) return;

        profileContainer.innerHTML = `
            <div class="m3-card p-4 p-md-5">
                <div class="d-flex justify-content-between align-items-start flex-wrap gap-3 mb-4">
                    <div>
                        <span class="m3-chip m3-chip-lavender mb-2">Attendee Profile</span>
                        <h1 class="h3 fw-bold mb-1" id="profileHeading">${escapeHtml(user.name)}</h1>
                        <p class="text-muted mb-0">${escapeHtml(user.email)}</p>
                    </div>
                    <a href="dashboard.html" class="btn btn-m3-outlined">Back to Dashboard</a>
                </div>

                <div class="m3-tonal-card p-4 mb-4">
                    <div class="small text-muted fw-semibold text-uppercase mb-1">Your Permanent Attendee UID</div>
                    <div class="d-flex align-items-center justify-content-between flex-wrap gap-3">
                        <span class="fs-2 fw-bold mono-code text-dark" id="attendeeUidText">${escapeHtml(user.uid)}</span>
                        <button type="button" class="btn btn-m3-tonal" id="copyUidBtn">Copy UID</button>
                    </div>
                    <div class="small text-muted mt-2">
                        Share this UID with friends so they can include you in group bookings.
                    </div>
                </div>

                <div id="profile-alert"></div>

                <form id="attendeeProfileForm" novalidate>
                    <div class="mb-3">
                        <label for="profName" class="form-label fw-semibold">Full Name</label>
                        <input type="text" class="form-control" id="profName" value="${escapeHtml(user.name)}" required>
                    </div>
                    <div class="mb-3">
                        <label for="profEmail" class="form-label fw-semibold">Email Address (Read-only)</label>
                        <input type="email" class="form-control" id="profEmail" value="${escapeHtml(user.email)}" disabled>
                    </div>
                    <div class="mb-4">
                        <label for="profPhone" class="form-label fw-semibold">Phone Number</label>
                        <input type="tel" class="form-control" id="profPhone" value="${escapeHtml(user.phone || '')}" required>
                    </div>
                    <button type="submit" class="btn btn-m3-primary">Save Profile Changes</button>
                </form>
            </div>
        `;

        document.getElementById('copyUidBtn').addEventListener('click', (e) => {
            copyToClipboard(user.uid, e.currentTarget);
        });

        document.getElementById('attendeeProfileForm').addEventListener('submit', async (e) => {
            e.preventDefault();
            clearAlert('profile-alert');
            try {
                const updated = await apiFetch('/auth/profile', {
                    method: 'PUT',
                    body: JSON.stringify({
                        name: document.getElementById('profName').value.trim(),
                        phone: document.getElementById('profPhone').value.trim()
                    })
                });
                document.getElementById('profileHeading').textContent = updated.name;
                showAlert('profile-alert', 'Profile updated successfully.', 'success');
            } catch (err) {
                showAlert('profile-alert', err.message, 'danger');
            }
        });
    }

    if (orgProfileContainer) {
        const user = await initNavbar('ORGANIZER');
        if (!user) return;

        orgProfileContainer.innerHTML = `
            <div class="m3-card p-4 p-md-5">
                <div class="d-flex justify-content-between align-items-start flex-wrap gap-3 mb-4">
                    <div>
                        <span class="m3-chip m3-chip-mint mb-2">Organizer Profile</span>
                        <h1 class="h3 fw-bold mb-1" id="orgProfileHeading">${escapeHtml(user.name)}</h1>
                        <p class="text-muted mb-0">${escapeHtml(user.email)}</p>
                    </div>
                    <a href="dashboard.html" class="btn btn-m3-outlined">Back to Dashboard</a>
                </div>

                <div id="org-profile-alert"></div>

                <form id="organizerProfileForm" novalidate>
                    <div class="mb-3">
                        <label for="orgProfName" class="form-label fw-semibold">Full Name</label>
                        <input type="text" class="form-control" id="orgProfName" value="${escapeHtml(user.name)}" required>
                    </div>
                    <div class="mb-3">
                        <label for="orgProfEmail" class="form-label fw-semibold">Email Address (Read-only)</label>
                        <input type="email" class="form-control" id="orgProfEmail" value="${escapeHtml(user.email)}" disabled>
                    </div>
                    <div class="mb-3">
                        <label for="orgProfOrgName" class="form-label fw-semibold">Organization / Department Name</label>
                        <input type="text" class="form-control" id="orgProfOrgName" value="${escapeHtml(user.organizationName || '')}" required>
                    </div>
                    <div class="mb-4">
                        <label for="orgProfPhone" class="form-label fw-semibold">Contact Phone</label>
                        <input type="tel" class="form-control" id="orgProfPhone" value="${escapeHtml(user.contactPhone || '')}" required>
                    </div>
                    <button type="submit" class="btn btn-m3-primary">Save Profile Changes</button>
                </form>
            </div>
        `;

        document.getElementById('organizerProfileForm').addEventListener('submit', async (e) => {
            e.preventDefault();
            clearAlert('org-profile-alert');
            try {
                const updated = await apiFetch('/auth/profile', {
                    method: 'PUT',
                    body: JSON.stringify({
                        name: document.getElementById('orgProfName').value.trim(),
                        organizationName: document.getElementById('orgProfOrgName').value.trim(),
                        contactPhone: document.getElementById('orgProfPhone').value.trim()
                    })
                });
                document.getElementById('orgProfileHeading').textContent = updated.name;
                showAlert('org-profile-alert', 'Profile updated successfully.', 'success');
            } catch (err) {
                showAlert('org-profile-alert', err.message, 'danger');
            }
        });
    }
});

function redirectByRole(role) {
    const root = getRelativeRoot();
    window.location.href = role === 'ORGANIZER'
        ? root + 'organizer/dashboard.html'
        : root + 'attendee/dashboard.html';
}
