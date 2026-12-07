const BASE_URL = window.APP_CONTEXT || "";

// --- Elements ---
const salaryInput = document.getElementById("salaryInput");
const setSalaryBtn = document.getElementById("setSalaryBtn");
const salaryValue = document.getElementById("salaryValue");

const budgetInput = document.getElementById("budgetInput");
const setBudgetBtn = document.getElementById("setBudgetBtn");
const budgetValue = document.getElementById("budgetValue");

const spentValue = document.getElementById("spentValue");
const remainingValue = document.getElementById("remainingValue");
const savingsValue = document.getElementById("savingsValue");
const categoryGrid = document.getElementById("categoryGrid");
const progressFill = document.getElementById("progressFill");

const expenseForm = document.getElementById("expenseForm");
const expenseTitle = document.getElementById("expenseTitle");
const expenseAmount = document.getElementById("expenseAmount");
const expenseCategory = document.getElementById("expenseCategory");
const expenseTableBody = document.getElementById("expenseTableBody");
const emptyMessage = document.getElementById("emptyMessage");

const logoutBtn = document.getElementById("logoutBtn");

// --- State ---

let salary = 0;
let budget = 0;
let expenses = [];
let income = [];

// --- Initial setup ---

salaryInput.value = salary;
budgetInput.value = budget;

loadExpenses();
loadIncome();
loadProfile();

// --- Load expenses from Java backend ---
async function loadExpenses() {
    try {
        const response = await fetch(
            `${BASE_URL}/expenses`
        );

        const data = await response.json();

        if (!response.ok || !data.success) {
            console.error("Failed to load expenses:", data.message);
            return;
        }

        expenses = data.expenses || [];

        renderAll();

    } catch (error) {
        console.error("Could not connect to server:", error);
        alert("Could not connect to the Java server. Make sure it is running.");
    }
}


// --- Load income from Java backend ---
async function loadIncome() {
    try {
        const response = await fetch(
            `${BASE_URL}/income`
        );

        const data = await response.json();

        if (!response.ok || !data.success) {
            console.error("Failed to load income:", data.message);
            return;
        }

        income = data.income || [];
        renderSummary();

    } catch (error) {
        console.error("Could not load income:", error);
    }
}



async function loadProfile() {
    try {
        const response = await fetch(
            `${BASE_URL}/profile`
        );

        const data = await response.json();

        if (!response.ok || !data.success) {
            console.error("Failed to load profile:", data.message);
            return;
        }

        salary = Number(data.salary) || 0;
        budget = Number(data.budget) || 0;

        salaryInput.value = salary;
        budgetInput.value = budget;

        renderSummary();
    } catch (error) {
        console.error("Could not load profile:", error);
    }
}



async function saveProfile() {
    const salaryText = salaryInput.value.trim();
    const budgetText = budgetInput.value.trim();

    const salaryAmount = Number(salaryText);
    const budgetAmount = Number(budgetText);

    if (
        salaryText === "" ||
        budgetText === "" ||
        !Number.isFinite(salaryAmount) ||
        !Number.isFinite(budgetAmount) ||
        salaryAmount < 0 ||
        budgetAmount < 0
    ) {
        alert("Enter valid, non-negative salary and budget amounts.");
        return;
    }

    try {
        const response = await fetch(`${BASE_URL}/profile`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({

                salary: salaryAmount,
                budget: budgetAmount
            })
        });

        const data = await response.json();

        if (!response.ok || !data.success) {
            alert(data.message || "Failed to save profile.");
            return;
        }

        salary = salaryAmount;
        budget = budgetAmount;
        renderSummary();

        alert("Salary and budget saved successfully!");
    } catch (error) {
        console.error("Could not save profile:", error);
        alert("Could not connect to the Java server.");
    }
}

setSalaryBtn.addEventListener("click", saveProfile);
setBudgetBtn.addEventListener("click", saveProfile);

// --- Add expense ---
expenseForm.addEventListener("submit", async (e) => {
    e.preventDefault();

    const title = expenseTitle.value.trim();
    const amount = parseFloat(expenseAmount.value);
    const category = expenseCategory.value;

    if (!title || isNaN(amount) || amount <= 0) {
        return;
    }

    try {
        const response = await fetch(`${BASE_URL}/expenses`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({

                title: title,
                amount: amount,
                category: category,
                date: getTodayDate()
            })
        });

        const data = await response.json();

        if (!response.ok || !data.success) {
            alert(data.message || "Failed to add expense.");
            return;
        }

        // Clear form
        expenseForm.reset();

        // Reload expenses from MySQL
        await loadExpenses();

    } catch (error) {
        console.error("Could not add expense:", error);
        alert("Could not connect to the Java server.");
    }
});

// --- Delete expense ---
async function deleteExpense(id) {

    try {
        const response = await fetch(
            `${BASE_URL}/expenses?id=${encodeURIComponent(id)}`,
            {
                method: "DELETE"
            }
        );

        const data = await response.json();

        if (!response.ok || !data.success) {
            alert(data.message || "Failed to delete expense.");
            return;
        }

        // Reload from MySQL
        await loadExpenses();

    } catch (error) {
        console.error("Could not delete expense:", error);
        alert("Could not connect to the Java server.");
    }
}

// --- Logout ---

logoutBtn.addEventListener("click", async () => {
    try {
        await fetch(`${BASE_URL}/logout`, {
            method: "POST",
            credentials: "same-origin"
        });
    } finally {
        window.location.replace(`${BASE_URL}/login.html`);
    }
});

// --- Rendering ---
function renderAll() {
    renderExpenseTable();
    renderSummary();
    renderCategoryOverview()
}

// --- Render expense table ---
function renderExpenseTable() {

    expenseTableBody.innerHTML = "";

    if (expenses.length === 0) {
        emptyMessage.style.display = "block";
        return;
    }

    emptyMessage.style.display = "none";

    expenses.forEach((exp) => {

        const row = document.createElement("tr");

        row.innerHTML = `
            <td>${escapeHtml(exp.title)}</td>
            <td>${escapeHtml(exp.category)}</td>
            <td>₹${Number(exp.amount).toFixed(2)}</td>
            <td>${exp.date}</td>
            <td>
                <button class="delete-btn" data-id="${exp.id}">
                    Remove
                </button>
            </td>
        `;

        expenseTableBody.appendChild(row);
    });

    document.querySelectorAll(".delete-btn").forEach((btn) => {

        btn.addEventListener("click", () => {
            deleteExpense(Number(btn.dataset.id));
        });

    });
}

// --- Render summary ---
function renderSummary() {

    
const now = new Date();
const currentYear = now.getFullYear();
const currentMonth = now.getMonth();

const spent = expenses.reduce((sum, exp) => {
    // Use the expense date to include only the current month
    const expenseDate = new Date(exp.date + "T00:00:00");

    if (
        expenseDate.getFullYear() === currentYear &&
        expenseDate.getMonth() === currentMonth
    ) {
        return sum + Number(exp.amount);
    }

    return sum;
}, 0);

const additionalIncome = income.reduce((sum, item) => {
    const incomeDate = new Date(item.date + "T00:00:00");

    if (
        incomeDate.getFullYear() === currentYear &&
        incomeDate.getMonth() === currentMonth
    ) {
        return sum + Number(item.amount);
    }

    return sum;
}, 0);

const remaining = budget - spent;
const savings = salary + additionalIncome - spent;

    salaryValue.textContent = `₹${salary.toFixed(2)}`;
    const additionalIncomeValue = document.getElementById("additionalIncomeValue");

if (additionalIncomeValue) {
    additionalIncomeValue.textContent = `₹${additionalIncome.toFixed(2)}`;
}
    
   
    budgetValue.textContent = `₹${budget.toFixed(2)}`;
    spentValue.textContent = `₹${spent.toFixed(2)}`;
    remainingValue.textContent = `₹${remaining.toFixed(2)} remaining`;
    savingsValue.textContent = `₹${savings.toFixed(2)}`;

    const percent =
        budget > 0
            ? Math.min((spent / budget) * 100, 100)
            : 0;

    progressFill.style.width = `${percent}%`;

    if (spent > budget && budget > 0) {

        progressFill.classList.add("over-budget");
        remainingValue.style.color = "#e74c3c";

    } else {

        progressFill.classList.remove("over-budget");
        remainingValue.style.color = "#333";
    }
}


function renderCategoryOverview() {
    if (!categoryGrid) return;

    const now = new Date();

    const totals = {
        Food: 0,
        Transport: 0,
        Bills: 0,
        Shopping: 0
    };

    expenses.forEach(exp => {
        const date = new Date(
            String(exp.date).slice(0, 10) + "T00:00:00"
        );

        const isCurrentMonth =
            !Number.isNaN(date.getTime()) &&
            date.getFullYear() === now.getFullYear() &&
            date.getMonth() === now.getMonth();

        if (
            isCurrentMonth &&
            Object.prototype.hasOwnProperty.call(totals, exp.category)
        ) {
            totals[exp.category] += Number(exp.amount) || 0;
        }
    });

    categoryGrid.querySelectorAll(".category-item").forEach(item => {
        const name = item.querySelector("strong")?.textContent.trim();
        const amount = item.querySelector("small");

        if (
            amount &&
            Object.prototype.hasOwnProperty.call(totals, name)
        ) {
            amount.textContent =
                `This month: ₹${totals[name].toFixed(2)}`;
        }
    });
}


// --- Today's date in MySQL format ---
function getTodayDate() {

    const today = new Date();

    const year = today.getFullYear();
    const month = String(today.getMonth() + 1).padStart(2, "0");
    const day = String(today.getDate()).padStart(2, "0");

    return `${year}-${month}-${day}`;
}

// --- Security helper ---
function escapeHtml(str) {

    const div = document.createElement("div");

    div.textContent = str;

    return div.innerHTML;
}
