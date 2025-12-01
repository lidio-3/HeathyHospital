// Unified API request tool (With Token + 401 interception)
async function request(url, options = {}) {
    // 1. Automatically carry Token
    const token = localStorage.getItem("token");
    if (!options.headers) options.headers = {};
    if (token) options.headers['token'] = token;

    // 2. Default to JSON format
    if ((options.method === 'POST' || options.method === 'PUT') && !options.headers['Content-Type']) {
        options.headers['Content-Type'] = 'application/json';
    }

    try {
        const response = await fetch(url, options);

        // 3. Intercept 401 (Not logged in / Token expired)
        if (response.status === 401) {
            alert("Login session has expired, please log in again");
            localStorage.removeItem("token");
            localStorage.removeItem("user");
            window.top.location.href = "/login.html"; // Force redirect
            return Promise.reject("Unauthorized");
        }

        // 4. Unified JSON parsing
        return await response.json();
    } catch (err) {
        console.error("Request error:", err);
        if(err !== "Unauthorized") alert("Network connection error, please check if the service is running");
        return Promise.reject(err);
    }
}

// Simple logout function for use by various pages
function logout() {
    if(confirm("Are you sure you want to logout?")) {
        localStorage.clear();
        window.location.href = "/login.html";
    }
}