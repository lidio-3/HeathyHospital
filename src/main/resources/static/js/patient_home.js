window.onload = function () {
    const user = JSON.parse(localStorage.getItem("user"));
    if (!user) {
        window.location.href = "/login.html";
        return;
    }
    document.getElementById("navUsername").innerText = "Hello, " + user.username;
    loadPatientProfile(user.userId);
};

async function loadPatientProfile(userId) {
    const result = await request('/api/patient/info?userId=' + userId);
    if (result.code === 200) {
        const p = result.data;
        document.getElementById("realName").innerText = p.realName;
        document.getElementById("gender").innerText = p.gender === 'M' ? 'Male' : 'Female';
        document.getElementById("age").innerText = p.age + " years old";
        document.getElementById("phone").innerText = p.phone;
        document.getElementById("idCard").innerText = p.idCard;
        document.getElementById("address").innerText = p.address;

        document.getElementById("loading").style.display = 'none';
        document.getElementById("profileData").style.display = 'block';
    } else {
        document.getElementById("loading").innerText = "Failed to load profile";
    }
}