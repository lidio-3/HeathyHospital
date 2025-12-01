window.onload = function () {
    const user = JSON.parse(localStorage.getItem("user"));
    if (!user) {
        window.location.href = "/login.html";
        return;
    }
    loadRecords(user.userId);
};

async function loadRecords(userId) {
    // Use request instead of fetch
    const result = await request('/api/patient/records?userId=' + userId);

    const container = document.getElementById("recordList");
    container.innerHTML = "";

    if (!result.data || result.data.length === 0) {
        container.innerHTML = `
                <div style='text-align:center; color:#999; padding:50px;'>
                    <div style="font-size:40px; margin-bottom:10px;">📁</div>
                    No medical records, stay healthy!
                </div>`;
        return;
    }

    result.data.forEach(item => {
        const card = document.createElement("div");
        card.className = "record-card";

        card.innerHTML = `
                <div class="record-header">
                    <div class="doc-info">
                        <span class="doc-tag">${item.deptName}</span>
                        ${item.doctorName} Doctor
                    </div>
                    <div class="date-info">📅 Visit Date: ${item.visitDate}</div>
                </div>

                <div class="section-title">🤒 Patient Symptoms (Symptom)</div>
                <div class="symptom-box">${item.symptom || '(Not filled)'}</div>

                <div class="section-title" style="color:#1890ff;">💊 Diagnosis & Advice (Diagnosis)</div>
                <div class="diagnosis-box">${item.diagnosis || '(Not filled by doctor)'}</div>
            `;
        container.appendChild(card);
    });
}