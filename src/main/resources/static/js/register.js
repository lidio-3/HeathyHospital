async function doRegister() {
    // 1. Get parameters
    const data = {
        username: document.getElementById("username").value,
        password: document.getElementById("password").value,
        realName: document.getElementById("realName").value,
        age: document.getElementById("age").value,
        gender: document.getElementById("gender").value,
        phone: document.getElementById("phone").value
    };

    // Simple validation
    if (!data.username || !data.password || !data.realName) {
        alert("Please fill in complete information");
        return;
    }

    try {
        // 2. Send request (Use general request tool, although no token needed here, it handles json conversion)
        const result = await request('/api/auth/register', {
            method: 'POST',
            body: JSON.stringify(data)
        });

        if (result.code === 200) {
            alert("🎉 Registration successful! Please login with your new account");
            window.location.href = "login.html";
        } else {
            alert("Registration failed: " + result.message);
        }
    } catch (err) {
        // Error handled or logged by request.js
    }
}