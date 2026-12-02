/**
 * Attendee 5-Tab Dashboard:
 * 1. Available Events (with category filter & organizer contact)
 * 2. Registered Events (with cancel + refund % confirmation)
 * 3. Completed Events (Attended / Unattended)
 * 4. Cancelled by Organizer (100% refund)
 * 5. Refunds (full refund history)
 */
document.addEventListener('DOMContentLoaded', async () => {
    const user = await initNavbar('ATTENDEE');
    if (!user) return;

    document.getElementById('welcomeSubtitle').textContent =
        `Welcome, ${user.name}. Discover academic events and manage your tickets.`;
    document.getElementById('headerUid').textContent = user.uid;
    document.getElementById('headerCopyUidBtn').addEventListener('click', (e) => {
        copyToClipboard(user.uid, e.currentTarget);
    });

    await loadCategories();
    await loadAllDashboardTabs();

    const categoryFilter = document.getElementById('categoryFilter');
    categoryFilter.addEventListener('change', () => {
        loadAvailableEvents(categoryFilter.value);
    });
});

async function loadAllDashboardTabs() {
    const category = document.getElementById('categoryFilter').value;
    await Promise.all([
        loadAvailableEvents(category),
        loadRegisteredTickets(),
        loadCompletedTickets(),
        loadCancelledByOrganizerTickets(),
        loadRefunds()
    ]);
}

async function loadCategories() {
    try {
        const categories = await apiFetch('/events/categories');
        const select = document.getElementById('categoryFilter');
        categories.forEach((cat) => {
            const opt = document.createElement('option');
            opt.value = cat.name;
            opt.textContent = cat.displayName;
            select.appendChild(opt);
        });
    } catch (err) {
        showAlert('dashboard-alert', err.message, 'danger');
    }
}

async function loadAvailableEvents(category = '') {
    const grid = document.getElementById('availableEventsGrid');
    grid.innerHTML = '<div class="col-12 text-muted">Loading available events...</div>';

    try {
        const query = category ? `?category=${encodeURIComponent(category)}` : '';
        const events = await apiFetch(`/attendee/events/available${query}`);

        if (events.length === 0) {
            grid.innerHTML = `
                <div class="col-12">
                    <div class="m3-tonal-card p-4 text-center text-muted">
                        No open upcoming events match your filter.
                    </div>
                </div>
            `;
            return;
        }

        grid.innerHTML = events.map((ev) => `
            <div class="col-md-6 col-lg-4">
                <div class="m3-card m3-card-hover p-4 h-100 d-flex flex-column">
                    <div class="d-flex justify-content-between align-items-center mb-2">
                        <span class="m3-chip m3-chip-lavender">${escapeHtml(ev.categoryDisplayName)}</span>
                        <span class="m3-chip m3-chip-mint">${formatCurrency(ev.ticketPrice)}</span>
                    </div>
                    <h2 class="h5 fw-bold mb-1">${escapeHtml(ev.title)}</h2>
                    <div class="small text-muted mb-2">${escapeHtml(ev.organizationName)}</div>
                    <p class="small text-muted flex-grow-1">${escapeHtml(ev.description)}</p>
                    <div class="m3-tonal-card p-3 small mb-3">
                        <div><strong>Organizer:</strong> ${escapeHtml(ev.organizerName)}</div>
                        <div><strong>Contact:</strong> ${escapeHtml(ev.organizerPhone)} &middot; ${escapeHtml(ev.organizerEmail)}</div>
                        <div><strong>When:</strong> ${formatDateTime(ev.startDateTime)}</div>
                        <div><strong>Venue:</strong> ${escapeHtml(ev.venue)}</div>
                        <div><strong>Seats Left:</strong> ${ev.availableSeats} / ${ev.totalSeats}</div>
                        <div><strong>Cancel Refund:</strong> ${ev.cancellationRefundPercent}%</div>
                    </div>
                    <a href="booking.html?eventId=${ev.id}" class="btn btn-m3-primary w-100">
                        Book Seats
                    </a>
                </div>
            </div>
        `).join('');
    } catch (err) {
        showAlert('dashboard-alert', err.message, 'danger');
    }
}

async function loadRegisteredTickets() {
    const grid = document.getElementById('registeredTicketsGrid');
    grid.innerHTML = '<div class="col-12 text-muted">Loading your registered events...</div>';

    try {
        const tickets = await apiFetch('/attendee/tickets/registered');

        if (tickets.length === 0) {
            grid.innerHTML = `
                <div class="col-12">
                    <div class="m3-tonal-card p-4 text-center text-muted">
                        You have no active upcoming event registrations yet.
                    </div>
                </div>
            `;
            return;
        }

        grid.innerHTML = tickets.map((t) => {
            const statusChip = t.status === 'USED'
                ? '<span class="m3-chip m3-chip-info">Checked In</span>'
                : '<span class="m3-chip m3-chip-mint">VALID</span>';

            const cancelBtn = t.canCancel
                ? `<button type="button" class="btn btn-sm btn-m3-danger-soft cancel-booking-btn"
                           data-booking-id="${t.bookingId}" data-refund-pct="${t.cancellationRefundPercent}">
                       Cancel (${t.cancellationRefundPercent}% Refund)
                   </button>`
                : '';

            return `
                <div class="col-md-6 col-lg-4">
                    <div class="m3-card p-4 h-100 d-flex flex-column">
                        <div class="d-flex justify-content-between align-items-center mb-2">
                            <span class="m3-chip m3-chip-lavender">${escapeHtml(t.eventCategoryDisplayName)}</span>
                            ${statusChip}
                        </div>
                        <h2 class="h5 fw-bold mb-1">${escapeHtml(t.eventTitle)}</h2>
                        <div class="small text-muted mb-3">${escapeHtml(t.organizationName)}</div>
                        <div class="m3-tonal-card p-3 mb-3 small">
                            <div><strong>Ticket Code:</strong> <code class="mono-code">${escapeHtml(t.ticketCode)}</code></div>
                            <div><strong>Organizer:</strong> ${escapeHtml(t.organizerName)}</div>
                            <div><strong>Contact:</strong> ${escapeHtml(t.organizerPhone)} &middot; ${escapeHtml(t.organizerEmail)}</div>
                            <div><strong>When:</strong> ${formatDateTime(t.eventStartDateTime)}</div>
                            <div><strong>Venue:</strong> ${escapeHtml(t.eventVenue)}</div>
                            <div><strong>Booked By:</strong> ${escapeHtml(t.initiatorName)}</div>
                        </div>
                        <div class="mt-auto d-flex flex-wrap gap-2">
                            <a href="ticket.html?code=${encodeURIComponent(t.ticketCode)}" class="btn btn-sm btn-m3-tonal flex-grow-1">
                                View Digital Ticket
                            </a>
                            ${cancelBtn}
                        </div>
                    </div>
                </div>
            `;
        }).join('');

        grid.querySelectorAll('.cancel-booking-btn').forEach((btn) => {
            btn.addEventListener('click', async () => {
                const bookingId = btn.getAttribute('data-booking-id');
                const refundPct = btn.getAttribute('data-refund-pct');
                if (!confirm(`Cancel this booking? All tickets in this booking will be voided, a ${refundPct}% refund will be issued, and you can re-book later if seats are available.`)) {
                    return;
                }
                try {
                    const res = await apiFetch(`/bookings/${bookingId}/cancel`, { method: 'POST' });
                    const refundMsg = res.refundAmount > 0
                        ? ` Refund of ₹${Number(res.refundAmount).toFixed(2)} (${res.refundPercentage}%) processed.`
                        : ' Refund entry recorded.';
                    showAlert('dashboard-alert', `Booking cancelled and seats released.${refundMsg}`, 'success');
                    await loadAllDashboardTabs();
                } catch (err) {
                    showAlert('dashboard-alert', err.message, 'danger');
                }
            });
        });
    } catch (err) {
        showAlert('dashboard-alert', err.message, 'danger');
    }
}

async function loadCompletedTickets() {
    const grid = document.getElementById('completedTicketsGrid');
    grid.innerHTML = '<div class="col-12 text-muted">Loading completed events...</div>';

    try {
        const tickets = await apiFetch('/attendee/tickets/completed');

        if (tickets.length === 0) {
            grid.innerHTML = `
                <div class="col-12">
                    <div class="m3-tonal-card p-4 text-center text-muted">
                        No completed events found.
                    </div>
                </div>
            `;
            return;
        }

        grid.innerHTML = tickets.map((t) => {
            const attendanceChip = t.attendanceStatus === 'Attended'
                ? '<span class="m3-chip m3-chip-mint">Attended</span>'
                : '<span class="m3-chip m3-chip-warning">Unattended</span>';

            return `
                <div class="col-md-6 col-lg-4">
                    <div class="m3-card p-4 h-100 d-flex flex-column">
                        <div class="d-flex justify-content-between align-items-center mb-2">
                            <span class="m3-chip m3-chip-lavender">${escapeHtml(t.eventCategoryDisplayName)}</span>
                            ${attendanceChip}
                        </div>
                        <h2 class="h5 fw-bold mb-1">${escapeHtml(t.eventTitle)}</h2>
                        <div class="small text-muted mb-2">${escapeHtml(t.organizationName)}</div>
                        <div class="m3-tonal-card p-3 small mb-3">
                            <div><strong>Organizer:</strong> ${escapeHtml(t.organizerName)}</div>
                            <div><strong>Contact:</strong> ${escapeHtml(t.organizerPhone)} &middot; ${escapeHtml(t.organizerEmail)}</div>
                            <div><strong>Date:</strong> ${formatDateTime(t.eventStartDateTime)}</div>
                            <div><strong>Ticket:</strong> <code class="mono-code">${escapeHtml(t.ticketCode)}</code> (${escapeHtml(t.status)})</div>
                            <div><strong>Venue:</strong> ${escapeHtml(t.eventVenue)}</div>
                        </div>
                        <a href="ticket.html?code=${encodeURIComponent(t.ticketCode)}" class="btn btn-sm btn-m3-outlined mt-auto">
                            View Ticket
                        </a>
                    </div>
                </div>
            `;
        }).join('');
    } catch (err) {
        showAlert('dashboard-alert', err.message, 'danger');
    }
}

async function loadCancelledByOrganizerTickets() {
    const grid = document.getElementById('cancelledTicketsGrid');
    grid.innerHTML = '<div class="col-12 text-muted">Loading cancelled events...</div>';

    try {
        const tickets = await apiFetch('/attendee/tickets/cancelled-by-organizer');

        if (tickets.length === 0) {
            grid.innerHTML = `
                <div class="col-12">
                    <div class="m3-tonal-card p-4 text-center text-muted">
                        No events have been cancelled by an organizer.
                    </div>
                </div>
            `;
            return;
        }

        grid.innerHTML = tickets.map((t) => `
            <div class="col-md-6 col-lg-4">
                <div class="m3-card p-4 h-100 d-flex flex-column">
                    <div class="d-flex justify-content-between align-items-center mb-2">
                        <span class="m3-chip m3-chip-lavender">${escapeHtml(t.eventCategoryDisplayName)}</span>
                        <span class="m3-chip m3-chip-danger">Cancelled by Organizer</span>
                    </div>
                    <h2 class="h5 fw-bold mb-1">${escapeHtml(t.eventTitle)}</h2>
                    <div class="small text-muted mb-2">${escapeHtml(t.organizationName)}</div>
                    <div class="m3-tonal-card p-3 small mb-3">
                        <div><strong>Organizer:</strong> ${escapeHtml(t.organizerName)}</div>
                        <div><strong>Contact:</strong> ${escapeHtml(t.organizerPhone)} &middot; ${escapeHtml(t.organizerEmail)}</div>
                        <div><strong>Scheduled:</strong> ${formatDateTime(t.eventStartDateTime)}</div>
                        <div><strong>Ticket:</strong> <code class="mono-code">${escapeHtml(t.ticketCode)}</code> (VOID)</div>
                        <div><strong>Refund Policy:</strong> <span class="text-success fw-semibold">100% Refunded</span></div>
                    </div>
                </div>
            </div>
        `).join('');
    } catch (err) {
        showAlert('dashboard-alert', err.message, 'danger');
    }
}

async function loadRefunds() {
    const container = document.getElementById('refundsContainer');
    container.innerHTML = '<div class="text-muted">Loading refunds...</div>';

    try {
        const refunds = await apiFetch('/attendee/refunds');

        if (refunds.length === 0) {
            container.innerHTML = '<div class="text-center text-muted py-3">No refunds have been issued yet.</div>';
            return;
        }

        const rows = refunds.map((r) => `
            <tr>
                <td class="fw-semibold">${escapeHtml(r.eventTitle)}</td>
                <td class="mono-code">${escapeHtml(r.bookingReference)}</td>
                <td>${formatCurrency(r.originalAmount)}</td>
                <td>${r.refundPercentage}%</td>
                <td class="fw-bold text-success">₹${Number(r.refundAmount).toFixed(2)}</td>
                <td class="small">${escapeHtml(r.reasonDisplay)}</td>
                <td><span class="m3-chip m3-chip-mint">${escapeHtml(r.status)}</span></td>
                <td class="small text-muted">${formatDateTime(r.refundedAt)}</td>
            </tr>
        `).join('');

        container.innerHTML = `
            <h2 class="h5 fw-bold mb-3">Your Refunds</h2>
            <div class="table-responsive">
                <table class="table table-m3 mb-0">
                    <thead>
                        <tr>
                            <th>Event</th>
                            <th>Booking Ref</th>
                            <th>Paid</th>
                            <th>Refund %</th>
                            <th>Refunded</th>
                            <th>Reason</th>
                            <th>Status</th>
                            <th>Date</th>
                        </tr>
                    </thead>
                    <tbody>${rows}</tbody>
                </table>
            </div>
        `;
    } catch (err) {
        showAlert('dashboard-alert', err.message, 'danger');
    }
}
