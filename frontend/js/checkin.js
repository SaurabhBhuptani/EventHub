/**
 * Organizer Attendee Roster & Live Ticket Verification Console.
 */
document.addEventListener('DOMContentLoaded', async () => {
    const user = await initNavbar('ORGANIZER');
    if (!user) return;

    const params = new URLSearchParams(window.location.search);
    const eventId = params.get('eventId');
    if (!eventId) {
        showAlert('checkinResultAlert', 'Missing eventId parameter.', 'danger');
        return;
    }

    await loadEventHeader(eventId);
    await loadRoster(eventId);

    document.getElementById('refreshRosterBtn').addEventListener('click', () => loadRoster(eventId));

    document.getElementById('checkinForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const input = document.getElementById('ticketCodeInput');
        const ticketCode = input.value.trim().toUpperCase();
        if (!ticketCode) return;

        try {
            const res = await apiFetch(`/organizer/events/${encodeURIComponent(eventId)}/checkin`, {
                method: 'POST',
                body: JSON.stringify({ ticketCode })
            });

            const detail = res.attendeeName
                ? ` — ${escapeHtml(res.attendeeName)} (${escapeHtml(res.attendeeUid)})`
                : '';

            document.getElementById('checkinResultAlert').innerHTML = `
                <div class="alert alert-${escapeHtml(res.alertType)} mb-0" role="alert">
                    <strong>${escapeHtml(res.message)}</strong>${detail}
                </div>
            `;

            if (res.outcome === 'APPROVED') {
                input.value = '';
                await loadRoster(eventId);
            }
        } catch (err) {
            showAlert('checkinResultAlert', err.message, 'danger');
        }
    });
});

async function loadEventHeader(eventId) {
    try {
        const ev = await apiFetch(`/organizer/events/${encodeURIComponent(eventId)}`);
        document.getElementById('checkinEventTitle').textContent = ev.title;
        document.getElementById('checkinEventMeta').textContent =
            `${ev.categoryDisplayName} · ${formatDateTime(ev.startDateTime)} · ${ev.venue} · Occupancy: ${ev.bookedSeats}/${ev.totalSeats}`;
    } catch (err) {
        showAlert('checkinResultAlert', err.message, 'danger');
    }
}

async function loadRoster(eventId) {
    const tbody = document.getElementById('rosterTableBody');
    try {
        const roster = await apiFetch(`/organizer/events/${encodeURIComponent(eventId)}/roster`);
        if (roster.length === 0) {
            tbody.innerHTML = '<tr><td colspan="6" class="text-muted text-center py-4">No attendees registered yet.</td></tr>';
            return;
        }

        tbody.innerHTML = roster.map((r) => {
            const statusChip = r.ticketStatus === 'VALID'
                ? '<span class="m3-chip m3-chip-mint">VALID</span>'
                : r.ticketStatus === 'USED'
                    ? '<span class="m3-chip m3-chip-info">USED</span>'
                    : '<span class="m3-chip m3-chip-danger">VOID</span>';

            return `
                <tr>
                    <td class="fw-semibold">${escapeHtml(r.attendeeName)}</td>
                    <td class="mono-code">${escapeHtml(r.attendeeUid)}</td>
                    <td class="mono-code fw-semibold">${escapeHtml(r.ticketCode)}</td>
                    <td class="small text-muted">${escapeHtml(r.bookedBy)}</td>
                    <td>${statusChip}</td>
                    <td class="small text-muted">${r.checkedInAt ? formatDateTime(r.checkedInAt) : '—'}</td>
                </tr>
            `;
        }).join('');
    } catch (err) {
        showAlert('checkinResultAlert', err.message, 'danger');
    }
}
