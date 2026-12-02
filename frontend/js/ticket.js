/**
 * Fetches and renders a single Digital Ticket Pass with Copy Ticket Code helper.
 */
document.addEventListener('DOMContentLoaded', async () => {
    const user = await initNavbar('ATTENDEE');
    if (!user) return;

    const params = new URLSearchParams(window.location.search);
    const code = params.get('code');
    if (!code) {
        showAlert('ticket-alert', 'No ticket code specified.', 'danger');
        return;
    }

    try {
        const t = await apiFetch(`/attendee/tickets/${encodeURIComponent(code)}`);
        const statusChip = t.status === 'VALID'
            ? '<span class="m3-chip m3-chip-mint">VALID</span>'
            : t.status === 'USED'
                ? '<span class="m3-chip m3-chip-info">CHECKED IN</span>'
                : '<span class="m3-chip m3-chip-danger">VOID / CANCELLED</span>';

        document.getElementById('ticketContainer').innerHTML = `
            <div class="ticket-pass p-4 p-md-5">
                <div class="d-flex justify-content-between align-items-center mb-3">
                    <span class="m3-chip m3-chip-lavender">${escapeHtml(t.eventCategoryDisplayName)}</span>
                    ${statusChip}
                </div>

                <h1 class="h3 fw-bold mb-1">${escapeHtml(t.eventTitle)}</h1>
                <p class="text-muted small mb-4">
                    ${escapeHtml(t.organizationName)} &middot; Hosted by ${escapeHtml(t.organizerName)}<br>
                    Contact: ${escapeHtml(t.organizerPhone)} &middot; ${escapeHtml(t.organizerEmail)}
                </p>

                <div class="row g-3 small mb-3">
                    <div class="col-sm-6">
                        <div class="text-muted">Attendee</div>
                        <div class="fw-semibold">${escapeHtml(t.attendeeName)}</div>
                        <div class="mono-code text-muted">${escapeHtml(t.attendeeUid)}</div>
                    </div>
                    <div class="col-sm-6">
                        <div class="text-muted">Venue</div>
                        <div class="fw-semibold">${escapeHtml(t.eventVenue)}</div>
                    </div>
                    <div class="col-sm-6">
                        <div class="text-muted">Event Start</div>
                        <div class="fw-semibold">${formatDateTime(t.eventStartDateTime)}</div>
                    </div>
                    <div class="col-sm-6">
                        <div class="text-muted">Booked By</div>
                        <div class="fw-semibold">${escapeHtml(t.initiatorName)}</div>
                    </div>
                </div>

                <div class="ticket-divider"></div>

                <div class="d-flex justify-content-between align-items-center flex-wrap gap-3">
                    <div>
                        <div class="small text-muted fw-semibold text-uppercase">Ticket Code</div>
                        <div class="fs-2 fw-bold mono-code">${escapeHtml(t.ticketCode)}</div>
                        ${t.checkedInAt ? `<div class="small text-muted">Checked in: ${formatDateTime(t.checkedInAt)}</div>` : ''}
                    </div>
                    <button type="button" class="btn btn-m3-tonal" id="copyTicketCodeBtn">Copy Code</button>
                </div>
            </div>
        `;

        document.getElementById('copyTicketCodeBtn').addEventListener('click', (e) => {
            copyToClipboard(t.ticketCode, e.currentTarget);
        });
    } catch (err) {
        showAlert('ticket-alert', err.message, 'danger');
    }
});
