window.onload = function () {
    const user = JSON.parse(localStorage.getItem("user"));
    if (!user || user.role !== 'NURSE') {
        alert('Permission denied');
        window.location.href = '/login.html';
        return;
    }
    loadTasks(user.userId);
};

async function loadTasks(userId) {
    const result = await request('/api/nurse/tasks?userId=' + userId);
    const tbody = document.getElementById("taskList");
    tbody.innerHTML = "";

    if (!result.data || result.data.length === 0) {
        document.getElementById("emptyMsg").style.display = 'block';
        return;
    }

    result.data.forEach(item => {
        const tr = document.createElement("tr");
        tr.innerHTML = `
            <td style="font-weight:bold; font-size:16px;">${item.real_name}</td>
            <td><span class="med-tag">${item.medication}</span></td>
            <td style="color:#666;">${item.usage_instruction}</td>
            <td>
                <button class="btn-finish" onclick="finishTask(${item.pres_id})">Confirm Dispense</button>
            </td>
        `;
        tbody.appendChild(tr);
    });
}

async function finishTask(presId) {
    if (!confirm("Confirm that medication has been dispensed to the patient?")) return;
    const result = await request('/api/nurse/finish?presId=' + presId, {method: 'POST'});
    if (result.code === 200) {
        alert("Operation successful");
        location.reload();
    }
}