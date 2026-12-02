/**
 * Organizer Dashboard: lists own events, occupancy, collected revenue, and manual status controls.
 */
document.addEventListener('DOMContentLoaded', async () => {
    const user = await initNavbar('ORGANIZER');
    if (!user) return;

    document.getElementById('orgSubtitle').textContent =
        `${user.organizationName} — Manage your events, seat capacity, and check-ins.`;

    await loadOrganizerEvents();
});

async function loadOrganizerEvents() {
    const grid = document.getElementById('organizerEventsGrid');
    grid.innerHTML = '<div class="col-12 text-muted">Loading your events...</div>';

    try {
        const events = await apiFetch('/organizer/events');

        if (events.length === 0) {
            grid.innerHTML = `
                <div class="col-12">
                    <div class="m3-tonal-card p-4 text-center text-muted">
                        You have not created any events yet. Click <strong>+ Create New Event</strong> to get started.
                    </div>
                </div>
            `;
            return;
        }

        grid.innerHTML = events.map((ev) => {
            const statusChip = renderStatusChip(ev.status);
            const canEdit = ev.status === 'OPEN' || ev.status === 'CLOSED';
            const toggleBtn = ev.status === 'OPEN'
                ? `<button class="btn btn-sm btn-m3-outlined status-btn" data-id="${ev.id}" data-status="CLOSED">Close Booking</button>`
                : ev.status === 'CLOSED'
                    ? `<button class="btn btn-sm btn-m3-mint status-btn" data-id="${ev.id}" data-status="OPEN">Reopen Booking</button>`
                    : '';

            const completeBtn = canEdit
                ? `<button class="btn btn-sm btn-m3-tonal status-btn" data-id="${ev.id}" data-status="COMPLETED">Mark Completed</button>`
                : '';

            const cancelBtn = canEdit
                ? `<button class="btn btn-sm btn-m3-danger-soft status-btn" data-id="${ev.id}" data-status="CANCELLED">Cancel Event</button>`
                : '';

            const editLink = canEdit
                ? `<a href="event-form.html?eventId=${ev.id}" class="btn btn-sm btn-m3-outlined">Edit</a>`
                : '';

            return `
                <div class="col-md-6">
                    <div class="m3-card p-4 h-100 d-flex flex-column">
                        <div class="d-flex justify-content-between align-items-center mb-2">
                            <span class="m3-chip m3-chip-lavender">${escapeHtml(ev.categoryDisplayName)}</span>
                            ${statusChip}
                        </div>
                        <h2 class="h5 fw-bold mb-1">${escapeHtml(ev.title)}</h2>
                        <div class="small text-muted mb-3">${formatDateTime(ev.startDateTime)} &middot; ${escapeHtml(ev.venue)} &middot; Cancel Refund: ${ev.cancellationRefundPercent}%</div>

                        <div class="row g-2 mb-3">
                            <div class="col-4">
                                <div class="m3-tonal-card p-2 text-center">
                                    <div class="small text-muted">Occupancy</div>
                                    <div class="fw-bold">${ev.bookedSeats} / ${ev.totalSeats}</div>
                                </div>
                            </div>
                            <div class="col-4">
                                <div class="m3-tonal-card p-2 text-center">
                                    <div class="small text-muted">Price</div>
                                    <div class="fw-bold">${formatCurrency(ev.ticketPrice)}</div>
                                </div>
                            </div>
                            <div class="col-4">
                                <div class="m3-tonal-card p-2 text-center">
                                    <div class="small text-muted">Revenue</div>
                                    <div class="fw-bold">₹${Number(ev.collectedRevenue || 0).toFixed(2)}</div>
                                </div>
                            </div>
                        </div>

                        <div class="mt-auto d-flex flex-wrap gap-2">
                            <a href="checkin.html?eventId=${ev.id}" class="btn btn-sm btn-m3-primary">Check-In &amp; Roster</a>
                            ${editLink}
                            ${toggleBtn}
                            ${completeBtn}
                            ${cancelBtn}
                        </div>
                    </div>
                </div>
            `;
        }).join('');

        grid.querySelectorAll('.status-btn').forEach((btn) => {
            btn.addEventListener('click', async () => {
                const eventId = btn.getAttribute('data-id');
                const targetStatus = btn.getAttribute('data-status');

                if (targetStatus === 'CANCELLED') {
                    if (!confirm('Cancel this event? All CONFIRMED bookings will be cancelled, VALID tickets voided, and 100% refunds issued to attendees.')) {
                        return;
                    }
                } else if (targetStatus === 'COMPLETED') {
                    if (!confirm('Mark this event as COMPLETED? Unused (VALID) tickets will be automatically voided.')) {
                        return;
                    }
                }

                try {
                    await apiFetch(`/organizer/events/${eventId}/status?status=${encodeURIComponent(targetStatus)}`, {
                        method: 'PATCH'
                    });
                    showAlert('org-alert', `Event status updated to ${targetStatus}.`, 'success');
                    await loadOrganizerEvents();
                } catch (err) {
                    showAlert('org-alert', err.message, 'danger');
                }
            });
        });
    } catch (err) {
        showAlert('org-alert', err.message, 'danger');
    }
}

function renderStatusChip(status) {
    switch (status) {
        case 'OPEN':
            return '<span class="m3-chip m3-chip-mint">OPEN</span>';
        case 'CLOSED':
            return '<span class="m3-chip m3-chip-warning">CLOSED</span>';
        case 'COMPLETED':
            return '<span class="m3-chip m3-chip-info">COMPLETED</span>';
        case 'CANCELLED':
            return '<span class="m3-chip m3-chip-danger">CANCELLED</span>';
        default:
            return `<span class="m3-chip m3-chip-lavender">${escapeHtml(status)}</span>`;
    }
}
