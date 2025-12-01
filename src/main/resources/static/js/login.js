async function doLogin() {
    const usernameStr = document.getElementById("username").value;
    const passwordStr = document.getElementById("password").value;
    const errorDiv = document.getElementById("errorMsg");

    // Login request does not need Token, so use request, but it is a special allowed interface
    // As long as the backend interceptor excludes /api/auth/login
    try {
        const result = await request('/api/auth/login', {
            method: 'POST',
            body: JSON.stringify({username: usernameStr, password: passwordStr})
        });

        if (result.code === 200) {
            // [Core] Save Token
            localStorage.setItem("token", result.data.token);
            localStorage.setItem("user", JSON.stringify(result.data.user));

            // Redirect
            const role = result.data.user.role; // Note: depends on your backend return structure, could be result.data.role
            if (role === 'PATIENT') location.href = 'patient_home.html';
            else if (role === 'DOCTOR') location.href = 'doctor_home.html';
            else if (role === 'NURSE') location.href = 'nurse_home.html';
            else if (role === 'ADMIN') location.href = 'admin_dashboard.html';
            else location.href = 'patient_home.html'; // Default fallback
        } else {
            showError(result.message || "Login failed");
        }
    } catch (err) {
        showError("Login service currently unavailable");
    }
}

function showError(msg) {
    const div = document.getElementById("errorMsg");
    div.style.display = 'block';
    div.innerText = msg;
}