const BASE_URL = window.APP_CONTEXT ||
    (window.location.pathname.split("/")[1]
        ? "/" + window.location.pathname.split("/")[1]
        : "");

function redirectToLogin() {
  window.location.replace(`${BASE_URL}/login.html`);
}

async function doLogout() {
  const confirmed = confirm("Are you sure you want to log out?");

  if (!confirmed) {
    return;
  }

  try {
    await fetch(`${BASE_URL}/logout`, {
      method: "POST",
      credentials: "same-origin"
    });
  } finally {
    redirectToLogin();
  }
}

document.getElementById("logoutBtn").addEventListener("click", doLogout);
document.getElementById("logoutBtn2").addEventListener("click", doLogout);


// --- Load authenticated user profile ---
async function loadUserProfile() {
  try {
    const response = await fetch(`${BASE_URL}/profile`, {
      method: "GET",
      credentials: "same-origin"
    });

    if (response.status === 401) {
      redirectToLogin();
      return;
    }

    const data = await response.json();

    if (!data.success) {
      console.error("Could not load user profile:", data.message);
      return;
    }

    const username = data.username || "User";

    document.getElementById("usernameDisplay").textContent = username;
    document.getElementById("accountUsername").textContent = username;
    document.getElementById("avatarLetter").textContent =
        username.charAt(0).toUpperCase();

  } catch (error) {
    console.error("Profile loading error:", error);
  }
}

loadUserProfile();


// --- Currency preference (frontend-only, harmless to store locally) ---
const currencySelect = document.getElementById("currencySelect");
const savedCurrency = localStorage.getItem("currencyPreference") || "INR";
currencySelect.value = savedCurrency;

currencySelect.addEventListener("change", () => {
  localStorage.setItem("currencyPreference", currencySelect.value);
});
