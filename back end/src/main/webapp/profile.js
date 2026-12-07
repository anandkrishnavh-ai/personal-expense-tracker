
const BASE_URL = window.APP_CONTEXT ||
    (window.location.pathname.split("/")[1]
        ? "/" + window.location.pathname.split("/")[1]
        : "");

const usernameDisplay = document.getElementById("usernameDisplay");
const avatarLetter = document.getElementById("avatarLetter");
const profileAvatar = document.getElementById("profileAvatar");
const profileUsername = document.getElementById("profileUsername");

const loadingMessage = document.getElementById("loadingMessage");
const profileForm = document.getElementById("profileForm");
const salaryInput = document.getElementById("salaryInput");
const budgetInput = document.getElementById("budgetInput");
const formMessage = document.getElementById("formMessage");

// Redirect to login if the server session has expired.
function redirectToLogin() {
  window.location.replace(`${BASE_URL}/login.html`);
}

// Logout through the server so the HttpSession is invalidated.
document.getElementById("logoutBtn").addEventListener("click", async () => {
  try {
    await fetch(`${BASE_URL}/logout`, {
      method: "POST",
      credentials: "same-origin"
    });
  } finally {
    redirectToLogin();
  }
});

async function loadProfile() {
  try {
    const res = await fetch(`${BASE_URL}/profile`, {
      method: "GET",
      credentials: "same-origin"
    });

    if (res.status === 401) {
      redirectToLogin();
      return;
    }

    const data = await res.json();

    const username = data.username || "User";
    const initial = username.charAt(0).toUpperCase();

    usernameDisplay.textContent = username;
    avatarLetter.textContent = initial;
    profileAvatar.textContent = initial;
    profileUsername.textContent = username;

    if (!res.ok || !data.success) {
      loadingMessage.textContent =
          data.message || "Could not load profile.";
      return;
    }

    // The server returns the profile data.
    salaryInput.value = data.salary;
    budgetInput.value = data.budget;

    // Username will be populated from the session in a later
    // authenticated profile endpoint response.
    loadingMessage.style.display = "none";
    profileForm.style.display = "block";

  } catch (err) {
    loadingMessage.textContent =
        "Could not reach the server. Please try again.";
    console.error(err);
  }
}

profileForm.addEventListener("submit", async (e) => {
  e.preventDefault();

  const salary = Number(salaryInput.value);
  const budget = Number(budgetInput.value);

  if (
      !Number.isFinite(salary) ||
      !Number.isFinite(budget) ||
      salary < 0 ||
      budget < 0
  ) {
    formMessage.textContent =
        "Salary and budget must be valid, non-negative numbers.";
    formMessage.style.color = "#dc2626";
    return;
  }

  formMessage.textContent = "Saving...";
  formMessage.style.color = "#64748b";

  try {
    const res = await fetch(`${BASE_URL}/profile`, {
      method: "POST",
      credentials: "same-origin",
      headers: {
        "Content-Type": "application/json"
      },
      body: JSON.stringify({ salary, budget })
    });

    if (res.status === 401) {
      redirectToLogin();
      return;
    }

    const data = await res.json();

    if (res.ok && data.success) {
      formMessage.textContent = "Profile updated successfully.";
      formMessage.style.color = "#16a34a";
    } else {
      formMessage.textContent =
          data.message || "Could not update profile.";
      formMessage.style.color = "#dc2626";
    }

  } catch (err) {
    formMessage.textContent =
        "Could not reach the server. Please try again.";
    formMessage.style.color = "#dc2626";
    console.error(err);
  }
});

loadProfile();
