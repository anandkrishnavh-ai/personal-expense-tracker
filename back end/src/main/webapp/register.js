
const form = document.getElementById("registerForm");
const message = document.getElementById("message");
const registerBtn = document.getElementById("registerBtn");

const BASE_URL = window.location.pathname.substring(
    0,
    window.location.pathname.lastIndexOf("/")
);

form.addEventListener("submit", async (e) => {
    e.preventDefault();

    const username = document.getElementById("username").value.trim();
    const password = document.getElementById("password").value;
    const confirmPassword = document.getElementById("confirmPassword").value;

    if (!username || !password || !confirmPassword) {
        message.textContent = "Please fill in all fields.";
        message.className = "error";
        return;
    }

    if (password !== confirmPassword) {
        message.textContent = "Passwords do not match.";
        message.className = "error";
        return;
    }

    registerBtn.disabled = true;
    message.textContent = "Creating account...";
    message.className = "";

    try {
        const response = await fetch(`${BASE_URL}/register`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            credentials: "same-origin",
            body: JSON.stringify({ username, password })
        });

        const data = await response.json();

        if (response.ok && data.success) {
            message.textContent = "Account created! Redirecting to login...";
            message.className = "success";

            setTimeout(() => {
                window.location.href = `${BASE_URL}/login.html`;
            }, 1200);
        } else {
            message.textContent = data.message || "Could not create account.";
            message.className = "error";
            registerBtn.disabled = false;
        }
    } catch (err) {
        message.textContent = "Could not reach server. Please try again.";
        message.className = "error";
        registerBtn.disabled = false;
        console.error(err);
    }
});

