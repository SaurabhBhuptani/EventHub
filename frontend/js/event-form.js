/**
 * Create & Edit Event Form handler for Organizers.
 */
document.addEventListener('DOMContentLoaded', async () => {
    const user = await initNavbar('ORGANIZER');
    if (!user) return;

    const params = new URLSearchParams(window.location.search);
    const eventId = params.get('eventId');

    await populateCategorySelect();

    if (eventId) {
        document.getElementById('formTitle').textContent = 'Edit Event';
        document.getElementById('saveEventBtn').textContent = 'Update Event';
        await loadExistingEvent(eventId);
    }

    document.getElementById('eventForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        clearAlert('event-form-alert');

        const payload = {
            title: document.getElementById('title').value.trim(),
            category: document.getElementById('category').value,
            description: document.getElementById('description').value.trim(),
            venue: document.getElementById('venue').value.trim(),
            startDateTime: document.getElementById('startDateTime').value,
            endDateTime: document.getElementById('endDateTime').value,
            ticketPrice: parseFloat(document.getElementById('ticketPrice').value || '0'),
            cancellationRefundPercent: parseInt(document.getElementById('cancellationRefundPercent').value || '0', 10),
            totalSeats: parseInt(document.getElementById('totalSeats').value, 10)
        };

        try {
            if (eventId) {
                await apiFetch(`/organizer/events/${encodeURIComponent(eventId)}`, {
                    method: 'PUT',
                    body: JSON.stringify(payload)
                });
            } else {
                await apiFetch('/organizer/events', {
                    method: 'POST',
                    body: JSON.stringify(payload)
                });
            }
            window.location.href = 'dashboard.html';
        } catch (err) {
            showAlert('event-form-alert', err.message, 'danger');
        }
    });
});

async function populateCategorySelect() {
    try {
        const categories = await apiFetch('/events/categories');
        const select = document.getElementById('category');
        select.innerHTML = categories
            .map((c) => `<option value="${escapeHtml(c.name)}">${escapeHtml(c.displayName)}</option>`)
            .join('');
    } catch (err) {
        showAlert('event-form-alert', err.message, 'danger');
    }
}

async function loadExistingEvent(eventId) {
    try {
        const ev = await apiFetch(`/organizer/events/${encodeURIComponent(eventId)}`);
        document.getElementById('title').value = ev.title;
        document.getElementById('category').value = ev.category;
        document.getElementById('description').value = ev.description;
        document.getElementById('venue').value = ev.venue;
        document.getElementById('startDateTime').value = toDatetimeLocalValue(ev.startDateTime);
        document.getElementById('endDateTime').value = toDatetimeLocalValue(ev.endDateTime);
        document.getElementById('ticketPrice').value = ev.ticketPrice;
        document.getElementById('cancellationRefundPercent').value = ev.cancellationRefundPercent;
        document.getElementById('totalSeats').value = ev.totalSeats;
    } catch (err) {
        showAlert('event-form-alert', err.message, 'danger');
    }
}

function toDatetimeLocalValue(isoString) {
    if (!isoString) return '';
    return isoString.slice(0, 16);
}
