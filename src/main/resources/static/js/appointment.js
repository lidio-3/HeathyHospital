window.onload = function () {
    doSearch();
};

async function doSearch() {
    const input = document.getElementById("symptomInput").value;
    const listDiv = document.getElementById("resultList");
    listDiv.innerHTML = "<div style='color:#999; grid-column: 1/-1; text-align: center;'>Finding the best doctor for you...</div>";

    try {
        // 1. Use request instead of fetch, automatically carry Token
        const result = await request('/api/appt/recommend?symptom=' + encodeURIComponent(input));

        listDiv.innerHTML = "";

        if (!result.data || result.data.length === 0) {
            listDiv.innerHTML = "<div style='color:#ff4d4f; grid-column: 1/-1; text-align: center;'>No matching department found, please try different keywords (e.g., Internal Medicine, Surgery)</div>";
            return;
        }

        document.getElementById("resultTitle").innerText = input ? "Recommended Specialists" : "Recent Popular Slots";

        result.data.forEach(item => {
            const card = document.createElement("div");
            card.className = "doc-card";
            // Add color class based on department
            if (item.dept_name === '内科') card.classList.add('dept-internal');
            else if (item.dept_name === '外科') card.classList.add('dept-surgery');
            else if (item.dept_name === '骨科') card.classList.add('dept-bone');

            card.innerHTML = `
                    <div class="doc-info">
                        <span class="doc-name">${item.doctorName}</span>
                        <span class="doc-title">${item.title}</span>
                    </div>
                    <div class="dept-tag">${item.dept_name}</div>
                    <div class="time-slot">
                        <div>📅 ${item.work_date}</div>
                        <div style="margin-top:4px; font-weight:bold;">⏰ ${item.start_time.substring(0, 5)} - ${item.end_time.substring(0, 5)}</div>
                    </div>
                    <button class="btn-book" onclick="book(${item.schedule_id})">Book Now</button>
                `;
            listDiv.appendChild(card);
        });

    } catch (err) {
        console.error(err); // request.js has handled the alert, just log here
    }
}

async function book(scheduleId) {
    const user = JSON.parse(localStorage.getItem("user"));
    if (!confirm("Are you sure you want to book this slot?")) return;

    try {
        // 2. POST request no longer needs headers
        const result = await request('/api/appt/book', {
            method: 'POST',
            body: JSON.stringify({userId: user.userId, scheduleId: scheduleId})
        });

        if (result.code === 200) {
            alert("🎉 Appointment successful! Please go to [My Appointments] for details");
            location.href = 'my_appointments.html';
        } else {
            alert("Booking failed: " + result.message);
        }
    } catch (err) {
        // Ignore, request.js has handled it
    }
}