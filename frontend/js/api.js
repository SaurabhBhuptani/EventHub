/**
 * Shared REST API client for EventHub decoupled frontend.
 * Matches the current hostname (localhost or 127.0.0.1) so JSESSIONID HttpSession cookies
 * remain first-party across ports 5500 and 8080.
 */
const API_HOST = window.location.hostname === '127.0.0.1' ? '127.0.0.1' : 'localhost';
const API_BASE_URL = `http://${API_HOST}:8080/api`;

async function apiFetch(endpoint, options = {}) {
    const { skipAuthRedirect = false, headers = {}, ...rest } = options;

    const response = await fetch(`${API_BASE_URL}${endpoint}`, {
        credentials: 'include',
        headers: {
            'Content-Type': 'application/json',
            ...headers
        },
        ...rest
    });

    if (response.status === 401) {
        if (!skipAuthRedirect) {
            window.location.href = getRelativeRoot() + 'login.html';
        }
        const errBody = await safeJson(response);
        throw new Error(errBody?.message || 'Unauthorized. Please log in.');
    }

    const data = await safeJson(response);

    if (!response.ok) {
        throw new Error(data?.message || `Request failed (${response.status})`);
    }

    return data;
}

async function safeJson(response) {
    const text = await response.text();
    if (!text) return null;
    try {
        return JSON.parse(text);
    } catch {
        return null;
    }
}

function getRelativeRoot() {
    const path = window.location.pathname;
    if (path.includes('/attendee/') || path.includes('/organizer/')) {
        return '../';
    }
    return './';
}

function showAlert(containerId, message, type = 'danger') {
    const container = document.getElementById(containerId);
    if (!container) return;
    container.innerHTML = `
        <div class="alert alert-${type} alert-dismissible fade show" role="alert">
            <span>${escapeHtml(message)}</span>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
        </div>
    `;
}

function clearAlert(containerId) {
    const container = document.getElementById(containerId);
    if (container) container.innerHTML = '';
}

function formatDateTime(isoString) {
    if (!isoString) return '—';
    const date = new Date(isoString);
    return date.toLocaleString('en-IN', {
        day: '2-digit',
        month: 'short',
        year: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
    });
}

function formatCurrency(amount) {
    if (amount === 0 || amount === 0.0) return 'FREE';
    return `₹${Number(amount).toFixed(2)}`;
}

async function copyToClipboard(text, buttonEl) {
    try {
        await navigator.clipboard.writeText(text);
        if (buttonEl) {
            const original = buttonEl.innerText;
            buttonEl.innerText = 'Copied!';
            setTimeout(() => {
                buttonEl.innerText = original;
            }, 1500);
        }
    } catch {
        alert('Copy failed. Value: ' + text);
    }
}

function escapeHtml(str) {
    if (str === null || str === undefined) return '';
    return String(str)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}
