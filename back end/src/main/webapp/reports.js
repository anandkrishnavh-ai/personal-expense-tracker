const BASE_URL = window.APP_CONTEXT ||
    (window.location.pathname.split("/")[1]
        ? "/" + window.location.pathname.split("/")[1]
        : "");

function redirectToLogin() {
  window.location.replace(`${BASE_URL}/login.html`);
}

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

const rangeSelect = document.getElementById("rangeSelect");

let expenses = [];
let income = [];
let loans = [];
let monthlySalary = 0;

async function loadAll() {
  try {
    const [expRes, incRes, loanRes, profileRes] = await Promise.all([
      fetch(`${BASE_URL}/expenses`, { credentials: "same-origin" }),
      fetch(`${BASE_URL}/income`, { credentials: "same-origin" }),
      fetch(`${BASE_URL}/loans`, { credentials: "same-origin" }),
      fetch(`${BASE_URL}/profile`, { credentials: "same-origin" })
    ]);

    if ([expRes, incRes, loanRes, profileRes].some(res => res.status === 401)) {
      redirectToLogin();
      return;
    }

    const expData = await expRes.json();
    const incData = await incRes.json();
    const loanData = await loanRes.json();
    
    const profileData = await profileRes.json();
    monthlySalary = profileData.success ? Number(profileData.salary) || 0 : 0;

    if (profileData.success) {
      const username = profileData.username || "User";

      document.getElementById("usernameDisplay").textContent = username;
      document.getElementById("avatarLetter").textContent =
          username.charAt(0).toUpperCase();
    }

    expenses = expData.success ? expData.expenses : [];
    income = incData.success ? incData.income : [];
    loans = loanData.success ? loanData.loans : [];

    render();
  } catch (err) {
    console.error("Could not load report data", err);
  }
}

rangeSelect.addEventListener("change", render);

function inSelectedRange(dateStr) {
  const range = rangeSelect.value;
  if (range === "all") return true;

  const date = new Date(dateStr);
  const now = new Date();

  if (range === "thisMonth") {
    return date.getFullYear() === now.getFullYear() && date.getMonth() === now.getMonth();
  }

  if (range === "lastMonth") {
    const lastMonth = new Date(now.getFullYear(), now.getMonth() - 1, 1);
    return date.getFullYear() === lastMonth.getFullYear() && date.getMonth() === lastMonth.getMonth();
  }

  return true;
}

function render() {
  const filteredExpenses = expenses.filter((e) => inSelectedRange(e.date));
  const filteredIncome = income.filter((i) => inSelectedRange(i.date));

  const totalExpenses = filteredExpenses.reduce((sum, e) => sum + parseFloat(e.amount), 0);
  const recordedIncome = filteredIncome.reduce(
  (sum, i) => sum + Number(i.amount || 0),
  0
);

const salaryForRange = rangeSelect.value === "all" ? 0 : monthlySalary;
const totalIncome = recordedIncome + salaryForRange;
const balance = totalIncome - totalExpenses;

  // Loans aren't date-filtered by the range selector - outstanding balance is a current snapshot.
  const outstanding = loans
    .filter((l) => !["paid", "repaid", "settled", "closed"].includes((l.status || "").toLowerCase()))
    .reduce((sum, l) => sum + parseFloat(l.amount), 0);

  document.getElementById("totalIncome").textContent = `₹${totalIncome.toFixed(2)}`;
  document.getElementById("totalExpenses").textContent = `₹${totalExpenses.toFixed(2)}`;
  document.getElementById("balanceValue").textContent = `₹${balance.toFixed(2)}`;
  document.getElementById("outstandingLoans").textContent = `₹${outstanding.toFixed(2)}`;

  document.getElementById("ieIncome").textContent = `₹${totalIncome.toFixed(2)}`;
  document.getElementById("ieExpenses").textContent = `₹${totalExpenses.toFixed(2)}`;

  renderCategoryBreakdown(filteredExpenses, totalExpenses);
  renderTransactions(filteredExpenses, filteredIncome);
}

function renderCategoryBreakdown(filteredExpenses, totalExpenses) {
  const container = document.getElementById("categoryBreakdown");
  const emptyMsg = document.getElementById("categoryEmptyMessage");
  container.innerHTML = "";

  if (filteredExpenses.length === 0) {
    emptyMsg.style.display = "block";
    return;
  }
  emptyMsg.style.display = "none";

  const byCategory = {};
  filteredExpenses.forEach((e) => {
    byCategory[e.category] = (byCategory[e.category] || 0) + parseFloat(e.amount);
  });

  Object.entries(byCategory)
    .sort((a, b) => b[1] - a[1])
    .forEach(([category, amount]) => {
      const percent = totalExpenses > 0 ? (amount / totalExpenses) * 100 : 0;

      const row = document.createElement("div");
      row.style.marginBottom = "16px";
      row.innerHTML = `
        <div style="display:flex; justify-content:space-between; margin-bottom:6px; font-size:14px;">
          <span class="category-badge">${escapeHtml(category)}</span>
          <strong>₹${amount.toFixed(2)}</strong>
        </div>
        <div class="progress-bar">
          <div class="progress-fill" style="width:${percent}%"></div>
        </div>
      `;
      container.appendChild(row);
    });
}

function renderTransactions(filteredExpenses, filteredIncome) {
  const tbody = document.getElementById("transactionsBody");
  const emptyMsg = document.getElementById("transactionsEmptyMessage");
  tbody.innerHTML = "";

  const combined = [
    ...filteredExpenses.map((e) => ({
      type: "Expense",
      title: e.title,
      category: e.category,
      amount: parseFloat(e.amount),
      date: e.date
    })),
    ...filteredIncome.map((i) => ({
      type: "Income",
      title: i.source,
      category: "-",
      amount: parseFloat(i.amount),
      date: i.date
    }))
  ].sort((a, b) => (a.date < b.date ? 1 : -1));

  if (combined.length === 0) {
    emptyMsg.style.display = "block";
    return;
  }
  emptyMsg.style.display = "none";

  combined.slice(0, 15).forEach((t) => {
    const row = document.createElement("tr");
    row.innerHTML = `
      <td>${t.type}</td>
      <td>${escapeHtml(t.title)}</td>
      <td>${t.category === "-" ? "-" : `<span class="category-badge">${escapeHtml(t.category)}</span>`}</td>
      <td>${t.type === "Income" ? "+" : "-"}₹${t.amount.toFixed(2)}</td>
      <td>${t.date}</td>
    `;
    tbody.appendChild(row);
  });
}

function escapeHtml(str) {
  const div = document.createElement("div");
  div.textContent = str;
  return div.innerHTML;
}

loadAll();
