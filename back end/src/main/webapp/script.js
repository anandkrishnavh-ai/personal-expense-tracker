
const form = document.getElementById("loginForm");
const message = document.getElementById("message");

const BASE_URL = window.location.pathname.substring(
    0,
    window.location.pathname.lastIndexOf("/")
);

form.addEventListener("submit", async (e) => {
    e.preventDefault();

    const username = document.getElementById("username").value.trim();
    const password = document.getElementById("password").value;

    message.textContent = "Checking...";
    message.className = "";

    if (!username || !password) {
        message.textContent = "Please enter username and password.";
        message.className = "error";
        return;
    }

    try {
        const response = await fetch(`${BASE_URL}/login`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            credentials: "same-origin",
            body: JSON.stringify({ username, password })
        });

        const data = await response.json();

        if (response.ok && data.success) {
            message.textContent = "Login successful! Redirecting...";
            message.className = "success";

            window.location.href = `${BASE_URL}/dashboard`;
        } else {
            message.textContent =
                data.message || "Invalid username or password.";
            message.className = "error";
        }

    } catch (err) {
        message.textContent = "Could not reach server. Please try again.";
        message.className = "error";
        console.error(err);
    }
});

