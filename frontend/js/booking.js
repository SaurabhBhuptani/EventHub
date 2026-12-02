/**
 * Group Booking via Attendee UIDs & Simulated Payment Gateway.
 */
document.addEventListener('DOMContentLoaded', async () => {
    const user = await initNavbar('ATTENDEE');
    if (!user) return;

    const params = new URLSearchParams(window.location.search);
    const eventId = params.get('eventId');
    if (!eventId) {
        showAlert('booking-alert', 'Missing eventId parameter.', 'danger');
        return;
    }

    let eventData = null;
    try {
        eventData = await apiFetch(`/events/${encodeURIComponent(eventId)}`);
    } catch (err) {
        showAlert('booking-alert', err.message, 'danger');
        return;
    }

    renderEventSummary(eventData);
    document.getElementById('seat1Info').textContent = `${user.name} (${user.uid})`;

    const seatCountInput = document.getElementById('seatCount');
    seatCountInput.max = Math.max(1, eventData.availableSeats);

    const paidSection = document.getElementById('paidPaymentSection');
    if (eventData.ticketPrice > 0) {
        paidSection.classList.remove('d-none');
    }
    document.getElementById('refundPolicyHint').textContent =
        `Attendee cancel refund: ${eventData.cancellationRefundPercent}% · Organizer cancel: 100%`;

    document.querySelectorAll('input[name="paymentMethod"]').forEach((radio) => {
        radio.addEventListener('change', () => {
            const isCard = document.getElementById('payCard').checked;
            document.getElementById('cardInputGroup').classList.toggle('d-none', !isCard);
            document.getElementById('upiInputGroup').classList.toggle('d-none', isCard);
        });
    });

    const updateDynamicFields = () => {
        let count = parseInt(seatCountInput.value, 10);
        if (isNaN(count) || count < 1) count = 1;
        if (count > eventData.availableSeats) count = eventData.availableSeats;

        const total = eventData.ticketPrice * count;
        document.getElementById('totalAmountDisplay').textContent = formatCurrency(total);

        const container = document.getElementById('additionalUidContainer');
        container.innerHTML = '';
        for (let i = 2; i <= count; i++) {
            const div = document.createElement('div');
            div.className = 'mb-3';
            div.innerHTML = `
                <label for="uidSeat${i}" class="form-label small fw-semibold">Seat ${i} — Additional Attendee UID</label>
                <input type="text" class="form-control mono-code additional-uid-input" id="uidSeat${i}"
                       placeholder="e.g., EH-U4P81X" required>
            `;
            container.appendChild(div);
        }
    };

    seatCountInput.addEventListener('input', updateDynamicFields);
    updateDynamicFields();

    document.getElementById('bookingForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        clearAlert('booking-alert');

        const seatCount = parseInt(seatCountInput.value, 10);
        const additionalUids = Array.from(document.querySelectorAll('.additional-uid-input'))
            .map((input) => input.value.trim().toUpperCase());

        let paymentMethod = 'FREE';
        let paymentReference = 'FREE';
        let cardExpiry = '';
        let cardCvv = '';

        if (eventData.ticketPrice > 0) {
            paymentMethod = document.querySelector('input[name="paymentMethod"]:checked').value;
            if (paymentMethod === 'UPI') {
                paymentReference = document.getElementById('upiId').value.trim();
                if (!/^[a-zA-Z0-9.\-_]{2,}@[a-zA-Z0-9]{2,}$/.test(paymentReference)) {
                    showAlert('booking-alert', 'Please enter a valid UPI ID (e.g., yourname@okaxis).', 'danger');
                    return;
                }
            } else {
                paymentReference = document.getElementById('cardNumber').value.trim();
                cardExpiry = document.getElementById('cardExpiry').value.trim();
                cardCvv = document.getElementById('cardCvv').value.trim();
                const digits = paymentReference.replace(/[\s-]+/g, '');
                if (!/^\d{16}$/.test(digits)) {
                    showAlert('booking-alert', 'Please enter a valid 16-digit card number.', 'danger');
                    return;
                }
                if (!/^(0[1-9]|1[0-2])\/\d{2}$/.test(cardExpiry)) {
                    showAlert('booking-alert', 'Please enter a valid card expiry (MM/YY).', 'danger');
                    return;
                }
                if (!/^\d{3,4}$/.test(cardCvv)) {
                    showAlert('booking-alert', 'Please enter a valid 3 or 4-digit CVV.', 'danger');
                    return;
                }
            }
        }

        try {
            const booking = await apiFetch('/bookings', {
                method: 'POST',
                body: JSON.stringify({
                    eventId: eventData.id,
                    seatCount,
                    additionalUids,
                    paymentMethod,
                    paymentReference,
                    cardExpiry,
                    cardCvv
                })
            });

            renderBookingConfirmation(booking);
        } catch (err) {
            showAlert('booking-alert', err.message, 'danger');
        }
    });
});

function renderEventSummary(ev) {
    document.getElementById('eventSummaryCard').innerHTML = `
        <span class="m3-chip m3-chip-lavender mb-2">${escapeHtml(ev.categoryDisplayName)}</span>
        <h1 class="h4 fw-bold mb-1">${escapeHtml(ev.title)}</h1>
        <div class="small text-muted mb-3">${escapeHtml(ev.organizationName)}</div>
        <p class="small text-muted">${escapeHtml(ev.description)}</p>
        <div class="m3-tonal-card p-3 small">
            <div class="mb-1"><strong>Organizer:</strong> ${escapeHtml(ev.organizerName)}</div>
            <div class="mb-1"><strong>Contact:</strong> ${escapeHtml(ev.organizerPhone)} &middot; ${escapeHtml(ev.organizerEmail)}</div>
            <div class="mb-1"><strong>Start:</strong> ${formatDateTime(ev.startDateTime)}</div>
            <div class="mb-1"><strong>End:</strong> ${formatDateTime(ev.endDateTime)}</div>
            <div class="mb-1"><strong>Venue:</strong> ${escapeHtml(ev.venue)}</div>
            <div class="mb-1"><strong>Price / Seat:</strong> ${formatCurrency(ev.ticketPrice)}</div>
            <div class="mb-1"><strong>Refund Policy:</strong> ${ev.cancellationRefundPercent}% on attendee cancel (100% if organizer cancels)</div>
            <div><strong>Available Seats:</strong> ${ev.availableSeats} / ${ev.totalSeats}</div>
        </div>
    `;
}

function renderBookingConfirmation(booking) {
    document.getElementById('bookingFormCard').classList.add('d-none');
    const card = document.getElementById('bookingConfirmationCard');
    card.classList.remove('d-none');

    const ticketRows = booking.tickets.map((t) => `
        <div class="d-flex justify-content-between align-items-center p-3 rounded-4 border bg-white mb-2">
            <div>
                <div class="fw-semibold">${escapeHtml(t.attendeeName)} <span class="text-muted small">(${escapeHtml(t.attendeeUid)})</span></div>
                <div class="small mono-code text-muted">Ticket: ${escapeHtml(t.ticketCode)}</div>
            </div>
            <a href="ticket.html?code=${encodeURIComponent(t.ticketCode)}" class="btn btn-sm btn-m3-tonal">View Ticket</a>
        </div>
    `).join('');

    card.innerHTML = `
        <span class="m3-chip m3-chip-mint mb-2">Booking Confirmed</span>
        <h2 class="h4 fw-bold mb-1">Seats Reserved &amp; Tickets Issued</h2>
        <p class="text-muted small mb-4">
            Booking Ref: <code class="mono-code">${escapeHtml(booking.bookingReference)}</code> &middot;
            Transaction ID: <code class="mono-code">${escapeHtml(booking.transactionId)}</code> (${escapeHtml(booking.paymentMethod)})
        </p>

        <div class="mb-4">
            <div class="small fw-semibold text-muted text-uppercase mb-2">Issued Tickets (${booking.seatCount})</div>
            ${ticketRows}
        </div>

        <a href="dashboard.html" class="btn btn-m3-primary w-100">Go to My Dashboard</a>
    `;
}
