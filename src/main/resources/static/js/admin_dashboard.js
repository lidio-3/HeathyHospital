let currentUsersPage = 1;
const pageSize = 10;

window.onload = function () {
    const user = JSON.parse(localStorage.getItem("user"));
    if (!user || user.role !== 'ADMIN') {
        alert("Permission denied");
        location.href = 'login.html';
        return;
    }

    loadDepts();
    loadUsers();
    loadDoctorsForSch();
};

function switchTab(tab) {
    document.querySelectorAll('.menu-item').forEach(el => el.classList.remove('active'));
    document.querySelectorAll('.panel').forEach(el => el.classList.remove('active'));

    if (tab === 'users') {
        document.querySelector('.menu-item:nth-child(1)').classList.add('active');
        document.getElementById('panel-users').classList.add('active');
    } else {
        document.querySelector('.menu-item:nth-child(2)').classList.add('active');
        document.getElementById('panel-schedule').classList.add('active');
    }
}

// --- User Management Logic ---

async function loadUsers(page = 1) {
    currentUsersPage = page;
    const keyword = document.getElementById("userKeyword") ? document.getElementById("userKeyword").value : "";

    // Call backend API
    const result = await request(`/api/admin/users?pageNum=${page}&pageSize=${pageSize}&keyword=${encodeURIComponent(keyword)}`);

    const tbody = document.getElementById('userTable');
    tbody.innerHTML = "";

    // result.data is now a PageInfo object, real list is in result.data.list
    const list = result.data.list;

    if (list.length === 0) {
        tbody.innerHTML = "<tr><td colspan='6' style='text-align:center; color:#999;'>No Data</td></tr>";
    }

    list.forEach(u => {
        const statusHtml = u.status === 1
            ? '<span class="tag tag-green">Normal</span>'
            : '<span class="tag tag-red">Disabled</span>';

        const btnStatus = u.status === 1
            ? `<button class="btn btn-danger" onclick="changeStatus(${u.user_id}, 0)">Disable</button>`
            : `<button class="btn btn-success" onclick="changeStatus(${u.user_id}, 1)">Enable</button>`;

        tbody.innerHTML += `
                <tr>
                    <td>${u.user_id}</td>
                    <td><b>${u.username}</b></td>
                    <td>${u.role}</td>
                    <td>${u.real_name || '-'}</td>
                    <td>${statusHtml}</td>
                    <td>
                        ${btnStatus}
                        <button class="btn btn-warn" onclick="resetPwd(${u.user_id})">Reset Pwd</button>
                    </td>
                </tr>
            `;
    });

    // [New] Render pagination buttons
    renderPagination(result.data);
}

// [New] Trigger search
function searchUsers() {
    loadUsers(1); // Reset to page 1 when searching
}

// [New] General pagination rendering function
function renderPagination(pageInfo) {
    const div = document.getElementById("pagination");
    div.innerHTML = "";

    // Previous page
    const prevDisabled = pageInfo.hasPreviousPage ? "" : "disabled";
    const prevStyle = pageInfo.hasPreviousPage ? "cursor:pointer; background:#fff;" : "cursor:not-allowed; background:#eee; color:#ccc;";

    // Next page
    const nextDisabled = pageInfo.hasNextPage ? "" : "disabled";
    const nextStyle = pageInfo.hasNextPage ? "cursor:pointer; background:#fff;" : "cursor:not-allowed; background:#eee; color:#ccc;";

    div.innerHTML = `
            <span style="color:#666; margin-right:10px;">Total ${pageInfo.total} items</span>
            <button onclick="loadUsers(${pageInfo.prePage})" ${prevDisabled} style="padding:5px 10px; border:1px solid #ddd; border-radius:4px; ${prevStyle}">Prev</button>
            <span style="font-weight:bold; color:#1890ff;"> Page ${pageInfo.pageNum} / ${pageInfo.pages} </span>
            <button onclick="loadUsers(${pageInfo.nextPage})" ${nextDisabled} style="padding:5px 10px; border:1px solid #ddd; border-radius:4px; ${nextStyle}">Next</button>
        `;
}

async function loadDepts() {
    const res = await request('/api/admin/depts');
    const sel = document.getElementById('deptSelect');
    sel.innerHTML = "";
    res.data.forEach(d => {
        sel.innerHTML += `<option value="${d.deptId}">${d.deptName}</option>`;
    });
}

async function addDoctor() {
    const data = {
        username: document.getElementById('newUsername').value,
        password: document.getElementById('newPassword').value,
        realName: document.getElementById('newRealName').value,
        deptId: document.getElementById('deptSelect').value,
        title: document.getElementById('titleSelect').value
    };
    if (!data.username || !data.realName) return alert("Please fill in completely");

    const res = await request('/api/admin/add-doctor', {method: 'POST', body: JSON.stringify(data)});
    if (res.code === 200) {
        alert("Added successfully");
        loadUsers();
        loadDoctorsForSch(); // Refresh doctor list in scheduling
    } else {
        alert(res.message);
    }
}

async function changeStatus(uid, status) {
    if (!confirm("Are you sure you want to perform this action?")) return;
    await request(`/api/admin/status?userId=${uid}&status=${status}`, {method: 'POST'});
    loadUsers();
}

async function resetPwd(uid) {
    if (!confirm("Are you sure you want to reset password to 123456?")) return;
    await request(`/api/admin/reset-pwd?userId=${uid}`, {method: 'POST'});
    alert("Reset successful");
}

// --- Schedule Management Logic ---

async function loadDoctorsForSch() {
    const res = await request('/api/admin/simple-doctors');
    const sel = document.getElementById('schDoctorSelect');
    sel.innerHTML = "";
    res.data.forEach(d => {
        sel.innerHTML += `<option value="${d.doctor_id}">${d.real_name}</option>`;
    });
}

async function generateSchedule() {
    const data = {
        doctorId: document.getElementById('schDoctorSelect').value,
        startDate: document.getElementById('startDate').value,
        endDate: document.getElementById('endDate').value,
        timeSlot: document.getElementById('timeSlot').value,
        maxCount: document.getElementById('maxCount').value
    };

    if (!data.startDate || !data.endDate) return alert("Please select date range");

    const res = await request('/api/admin/schedule/batch', {method: 'POST', body: JSON.stringify(data)});
    if (res.code === 200) {
        alert(res.data); // Display how many items generated
    } else {
        alert(res.message);
    }
}