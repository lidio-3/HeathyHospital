let currentUser = null;
window.onload = function () {
    currentUser = JSON.parse(localStorage.getItem("user"));
    if (!currentUser) window.location.href = "/login.html";
    document.getElementById("docName").innerText = "Dr. " + currentUser.username;
    loadPending();
};

function switchTab(tab) {
    document.querySelectorAll('.nav-item').forEach(el => el.classList.remove('active'));
    document.querySelectorAll('.main-panel').forEach(el => el.classList.remove('active'));

    if (tab === 'pending') {
        document.querySelector('.nav-item:nth-child(1)').classList.add('active');
        document.getElementById('panel-pending').classList.add('active');
        loadPending();
    } else {
        document.querySelector('.nav-item:nth-child(2)').classList.add('active');
        document.getElementById('panel-history').classList.add('active');
        loadHistory();
    }
}

async function loadPending() {
    const result = await request('/api/doctor/pending-list?userId=' + currentUser.userId);
    const div = document.getElementById("patientList");
    div.innerHTML = "";
    if (!result.data || result.data.length === 0) {
        div.innerHTML = "<div style='color:#999; padding:20px; text-align:center;'>No waiting patients</div>";
        return;
    }
    result.data.forEach(item => {
        div.innerHTML += `
                <div class="list-item">
                    <div>
                        <span style="font-weight:bold; font-size:16px;">${item.real_name}</span>
                        <span style="color:#666; margin-left:8px;">(${item.gender === 'M' ? 'Male' : 'Female'} ${item.age} years old)</span>
                    </div>
                    <button class="btn-treat" onclick="startTreat(${item.apt_id}, ${item.patient_id}, '${item.real_name}')">Consult</button>
                </div>`;
    });
}

async function loadHistory() {
    const result = await request('/api/doctor/my-patients?userId=' + currentUser.userId);
    const div = document.getElementById("historyList");
    div.innerHTML = "";
    if (!result.data || result.data.length === 0) {
        div.innerHTML = "<div style='color:#999; padding:20px; text-align:center;'>No records</div>";
        return;
    }
    result.data.forEach(item => {
        div.innerHTML += `
                <div class="list-item">
                    <div>
                        <span style="font-weight:bold;">${item.real_name}</span>
                        <span style="color:#666; margin-left:8px;">(${item.gender}, ${item.age} years old)</span>
                        <div style="font-size:12px; color:#999;">📞 ${item.phone || 'No Phone'}</div>
                    </div>
                    <button style="padding:6px 12px; cursor:pointer; background:#fff; border:1px solid #ddd; border-radius:4px;" onclick="viewHistory(${item.patient_id}, '${item.real_name}')">📄 View Record</button>
                </div>`;
    });
}

async function viewHistory(patientId, name) {
    document.getElementById("historyModal").style.display = 'flex';
    document.getElementById("modalTitle").innerText = name + " - Medical History";
    const body = document.getElementById("modalBody");
    body.innerHTML = "Loading data...";

    const result = await request('/api/doctor/patient-records?patientId=' + patientId);

    body.innerHTML = "";
    if (!result.data || result.data.length === 0) {
        body.innerHTML = "<div style='text-align:center; color:#999;'>No historical records</div>";
        return;
    }

    result.data.forEach(record => {
        body.innerHTML += `
                <div class="record-card">
                    <div style="display:flex; justify-content:space-between; border-bottom:1px dashed #ddd; padding-bottom:5px; margin-bottom:8px;">
                        <span style="font-weight:bold; color:#1890ff;">${record.visitDate}</span>
                        <span style="color:#666; font-size:12px;">${record.deptName} - ${record.doctorName}</span>
                    </div>
                    <div style="font-size:13px;"><b>🤒 Symptoms:</b> ${record.symptom}</div>
                    <div style="font-size:13px; margin-top:5px;"><b>💊 Diagnosis:</b> ${record.diagnosis}</div>
                </div>`;
    });
}

function closeHistoryModal() {
    document.getElementById("historyModal").style.display = 'none';
}

function startTreat(aptId, patId, name) {
    document.getElementById("treatPanel").style.display = 'block';
    document.getElementById("curPatName").innerText = name;
    document.getElementById("curAptId").value = aptId;
    document.getElementById("curPatId").value = patId;
    // Clear form
    document.getElementById("symptom").value = "";
    document.getElementById("diagnosis").value = "";
    document.getElementById("medication").value = "";
    document.getElementById("usage").value = "";
}

async function submitRecord() {
    if (!confirm("Are you sure you want to submit the medical record and complete the consultation?")) return;
    const data = {
        userId: currentUser.userId,
        aptId: document.getElementById("curAptId").value,
        patientId: document.getElementById("curPatId").value,
        symptom: document.getElementById("symptom").value,
        diagnosis: document.getElementById("diagnosis").value,
        medication: document.getElementById("medication").value,
        usageInstruction: document.getElementById("usage").value
    };

    const result = await request('/api/doctor/treat-v2', {
        method: 'POST',
        body: JSON.stringify(data)
    });

    if (result.code === 200) {
        alert("Consultation completed!");
        document.getElementById("treatPanel").style.display = 'none';
        loadPending();
    }
}