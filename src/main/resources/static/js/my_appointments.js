window.onload = function () {
    const user = JSON.parse(localStorage.getItem("user"));
    if (!user) {
        window.location.href = "/login.html";
        return;
    }
    loadAppointments(user.userId);
};

async function loadAppointments(userId) {
    // Use request instead of fetch
    const result = await request('/api/appt/my-list?userId=' + userId);

    const tbody = document.getElementById("tableBody");
    tbody.innerHTML = "";

    if (!result.data || result.data.length === 0) {
        document.getElementById("emptyMsg").style.display = 'block';
        return;
    }

    result.data.forEach(item => {
        const tr = document.createElement("tr");

        let statusHtml = '';
        let actionHtml = '';

        if (item.status === 0) {
            statusHtml = '<span class="badge status-booked">Booked</span>';
            actionHtml = `<button class="btn-cancel" onclick="cancelAppt(${item.aptId})">Cancel</button>`;
        } else if (item.status === 1) {
            statusHtml = '<span class="badge status-finished">Completed</span>';
            actionHtml = '<span class="btn-disabled">Completed</span>';
        } else {
            statusHtml = '<span class="badge status-cancelled">Cancelled</span>';
            actionHtml = '<span class="btn-disabled">Expired</span>';
        }

        tr.innerHTML = `
                <td style="font-weight:bold;">${item.workDate}</td>
                <td>${item.startTime}</td>
                <td>${item.deptName}</td>
                <td>${item.doctorName}</td>
                <td>${statusHtml}</td>
                <td>${actionHtml}</td>
            `;
        tbody.appendChild(tr);
    });
}

async function cancelAppt(aptId) {
    if (!confirm("Are you sure you want to cancel this appointment?\nThe slot will be released to other patients.")) return;

    // POST request, automatically carries Token
    const result = await request('/api/appt/cancel?aptId=' + aptId, {method: 'POST'});

    if (result.code === 200) {
        alert("✅ Cancelled successfully");
        location.reload();
    } else {
        alert("Cancellation failed: " + result.message);
    }
}