const BASE_URL = window.APP_CONTEXT ||
    (window.location.pathname.split("/")[1]
        ? "/" + window.location.pathname.split("/")[1]
        : "");

function redirectToLogin() {
    window.location.replace(`${BASE_URL}/login.html`);
}

let allExpenses = [];


const DEFAULT_CATEGORIES = [
    "Food",
    "Transport",
    "Bills",
    "Shopping",
    "Entertainment",
    "Other"
];

let availableCategories = [...DEFAULT_CATEGORIES];

async function loadCategories() {
    try {
        const response = await fetch(`${BASE_URL}/categories`, {
            credentials: "same-origin"
        });

        if (response.status === 401) {
            redirectToLogin();
            return;
        }

        const data = await response.json();

        if (!response.ok || !data.success) {
            throw new Error(data.message || "Unable to load categories");
        }

        const customCategories = (data.categories || [])
            .map(category => category.name)
            .filter(Boolean);

        availableCategories = [
            ...new Set([...DEFAULT_CATEGORIES, ...customCategories])
        ];

        const expenseCategory = document.getElementById("expenseCategory");
        const currentValue = expenseCategory.value;

        expenseCategory.innerHTML =
            '<option value="">Select category</option>' +
            availableCategories.map(category =>
                `<option value="${escapeAttribute(category)}">${escapeHtml(category)}</option>`
            ).join("");

        if (availableCategories.includes(currentValue)) {
            expenseCategory.value = currentValue;
        }

    } catch (error) {
        console.error("Category loading error:", error);
    }
}


const usernameDisplay = document.getElementById("usernameDisplay");
const expenseForm = document.getElementById("expenseForm");
const expenseTableBody = document.getElementById("expenseTableBody");
const emptyMessage = document.getElementById("emptyMessage");
const expenseCountText = document.getElementById("expenseCountText");
const formMessage = document.getElementById("formMessage");

const searchInput = document.getElementById("searchInput");
const filterCategory = document.getElementById("filterCategory");
const filterMonth = document.getElementById("filterMonth");
const expenseDate = document.getElementById("expenseDate");



if (expenseDate) {
    expenseDate.value = new Date().toISOString().split("T")[0];
}


/* =========================
   LOAD EXPENSES
========================= */

async function loadExpenses() {

    try {

        const response = await fetch(
            `${BASE_URL}/expenses`
        );

        if (response.status === 401) {
            redirectToLogin();
            return;
        }

        const data = await response.json();

        if (!response.ok || !data.success) {
            throw new Error(data.message || "Unable to load expenses");
        }

        allExpenses = Array.isArray(data.expenses)
            ? data.expenses
            : [];

        populateCategoryFilter();
        renderExpenses();

    } catch (error) {

        console.error("Expense loading error:", error);

        expenseTableBody.innerHTML = `
            <tr>
                <td colspan="5" class="empty-message">
                    Could not connect to the server.
                </td>
            </tr>
        `;

        emptyMessage.style.display = "none";
    }
}


/* =========================
   ADD EXPENSE
========================= */

expenseForm.addEventListener("submit", async function (event) {

    event.preventDefault();

    const title = document.getElementById("expenseTitle").value.trim();
    const amount = document.getElementById("expenseAmount").value;
    const category = document.getElementById("expenseCategory").value;
    const date = document.getElementById("expenseDate").value;

    clearMessage();

    if (!title || !amount || !category || !date) {
        showMessage("Please fill in all expense fields.", "error");
        return;
    }

    if (Number(amount) <= 0) {
        showMessage(
            "Expense amount must be greater than zero.",
            "error"
        );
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
                amount: Number(amount),
                category: category,
                date: date
            })
        });

        if (response.status === 401) {
            redirectToLogin();
            return;
        }

        const data = await response.json();

        if (!response.ok || !data.success) {
            throw new Error(
                data.message || "Unable to add expense"
            );
        }

        showMessage(
            "Expense added successfully.",
            "success"
        );

        expenseForm.reset();

        expenseDate.value =
            new Date().toISOString().split("T")[0];

        await loadExpenses();

    } catch (error) {

        console.error("Expense add error:", error);

        showMessage(
            error.message || "Could not add expense.",
            "error"
        );
    }
});


/* =========================
   DISPLAY EXPENSES
========================= */

function renderExpenses() {

    const search =
        searchInput.value.trim().toLowerCase();

    const category =
        filterCategory.value;

    const monthFilter =
        filterMonth.value;

    const filteredExpenses =
        allExpenses.filter(expense => {

            const matchesSearch =
                !search ||
                String(expense.title || "")
                    .toLowerCase()
                    .includes(search) ||
                String(expense.category || "")
                    .toLowerCase()
                    .includes(search);

            const matchesCategory =
                !category ||
                expense.category === category;

            const matchesMonth =
                !monthFilter ||
                matchesMonthFilter(
                    expense.date,
                    monthFilter
                );

            return (
                matchesSearch &&
                matchesCategory &&
                matchesMonth
            );
        });


    /* TOTAL EXPENSES */

    const total =
        allExpenses.reduce(
            (sum, expense) =>
                sum + Number(expense.amount || 0),
            0
        );


    /* CURRENT MONTH */

    const monthlyTotal =
        allExpenses
            .filter(expense =>
                isCurrentMonth(expense.date)
            )
            .reduce(
                (sum, expense) =>
                    sum + Number(expense.amount || 0),
                0
            );


    document.getElementById("totalExpenses")
        .textContent =
        formatCurrency(total);

    document.getElementById("monthlyExpenses")
        .textContent =
        formatCurrency(monthlyTotal);

    document.getElementById("expenseCount")
        .textContent =
        allExpenses.length;


    expenseCountText.textContent =
        `Showing ${filteredExpenses.length} of ${allExpenses.length} expense${allExpenses.length === 1 ? "" : "s"}.`;


    /* NO RESULTS */

    if (filteredExpenses.length === 0) {

        expenseTableBody.innerHTML = "";

        emptyMessage.style.display = "block";

        emptyMessage.textContent =
            allExpenses.length === 0
                ? "No expenses added yet."
                : "No expenses match your current filters.";

        return;
    }


    emptyMessage.style.display = "none";


    /* DISPLAY TABLE */

    expenseTableBody.innerHTML =
        filteredExpenses.map(expense => {

            const id = Number(expense.id);

            return `
                <tr>

                    <td>
                        ${escapeHtml(expense.title)}
                    </td>

                    <td>
                        <span class="category-badge">
                            ${escapeHtml(
                                expense.category || "Other"
                            )}
                        </span>
                    </td>

                    <td class="amount-cell">
                        ${formatCurrency(expense.amount)}
                    </td>

                    <td>
                        ${escapeHtml(
                            expense.date || "-"
                        )}
                    </td>
                      <td>

    <button
        class="edit-expense-btn"
        onclick="editExpense(${id})">

        Edit

    </button>

    <button
        class="delete-expense-btn"
        onclick="deleteExpense(${id})">

        Delete

    </button>

</td>

                </tr>
            `;

        }).join("");
}


async function editExpense(id) {

    const expense =
        allExpenses.find(
            item => Number(item.id) === Number(id)
        );

    if (!expense) {
        return;
    }

    const title =
        prompt("Enter expense title:", expense.title);

    if (title === null) {
        return;
    }

    const amount =
        prompt("Enter expense amount:", expense.amount);

    if (amount === null) {
        return;
    }

    const category =
        prompt(
            "Enter category:",
            expense.category || "Other"
        );

    if (category === null) {
        return;
    }

    const date =
        prompt(
            "Enter expense date (YYYY-MM-DD):",
            expense.date
        );

    if (date === null) {
        return;
    }

    try {

        const response =
            await fetch(
                `${BASE_URL}/expenses`,
                {
                    method: "PUT",

                    headers: {
                        "Content-Type":
                            "application/json"
                    },

                    body: JSON.stringify({
                        id: expense.id,

                        title: title.trim(),
                        amount: amount.trim(),
                        category: category.trim(),
                        date: date.trim()
                    })
                }
            );


        if (response.status === 401) {
            redirectToLogin();
            return;
        }

        const data =
            await response.json();

        if (!response.ok || !data.success) {

            throw new Error(
                data.message ||
                "Unable to update expense"
            );
        }

        await loadExpenses();

        showMessage(
            "Expense updated successfully.",
            "success"
        );

    } catch (error) {

        console.error(
            "Expense edit error:",
            error
        );

        showMessage(
            error.message ||
            "Could not update expense.",
            "error"
        );
    }
}




/* =========================
   DELETE EXPENSE
========================= */

async function deleteExpense(id) {

    const expense =
        allExpenses.find(
            item =>
                Number(item.id) === Number(id)
        );

    if (!expense) {
        return;
    }


    const confirmed =
        confirm(
            `Delete "${expense.title}" from your expenses?`
        );

    if (!confirmed) {
        return;
    }


    try {

        const response = await fetch(
            `${BASE_URL}/expenses?id=${encodeURIComponent(id)}`,
            {
                method: "DELETE"
            }
        );

        if (response.status === 401) {
            redirectToLogin();
            return;
        }


        const data =
            await response.json();


        if (!response.ok || !data.success) {

            throw new Error(
                data.message ||
                "Unable to delete expense"
            );
        }


        await loadExpenses();


    } catch (error) {

        console.error(
            "Expense delete error:",
            error
        );

        showMessage(
            error.message ||
            "Could not delete expense.",
            "error"
        );
    }
}


/* =========================
   CATEGORY FILTER
========================= */

function populateCategoryFilter() {

    const currentValue =
        filterCategory.value;


    const categories = [
        ...new Set([
            ...availableCategories,
            ...allExpenses
                .map(expense => expense.category)
                .filter(Boolean)
        ])
    ].sort();


    filterCategory.innerHTML =
        `<option value="">All Categories</option>` +

        categories
            .map(category =>

                `<option value="${escapeAttribute(category)}">
                    ${escapeHtml(category)}
                </option>`

            )
            .join("");


    if (categories.includes(currentValue)) {
        filterCategory.value =
            currentValue;
    }
}


/* =========================
   DATE FILTER HELPERS
========================= */

function isCurrentMonth(dateString) {

    if (!dateString) {
        return false;
    }


    const date =
        new Date(
            dateString + "T00:00:00"
        );

    const now =
        new Date();


    return (
        date.getFullYear() ===
            now.getFullYear() &&

        date.getMonth() ===
            now.getMonth()
    );
}


function isPreviousMonth(dateString) {

    if (!dateString) {
        return false;
    }


    const date =
        new Date(
            dateString + "T00:00:00"
        );

    const now =
        new Date();


    const previousMonth =
        new Date(
            now.getFullYear(),
            now.getMonth() - 1,
            1
        );


    return (
        date.getFullYear() ===
            previousMonth.getFullYear() &&

        date.getMonth() ===
            previousMonth.getMonth()
    );
}


function matchesMonthFilter(
    dateString,
    filter
) {

    if (filter === "current") {
        return isCurrentMonth(dateString);
    }


    if (filter === "previous") {
        return isPreviousMonth(dateString);
    }


    return true;
}


/* =========================
   MESSAGES
========================= */

function showMessage(
    message,
    type
) {

    formMessage.textContent =
        message;

    formMessage.className =
        `form-message ${type}`;
}


function clearMessage() {

    formMessage.textContent =
        "";

    formMessage.className =
        "form-message";
}


/* =========================
   FORMAT CURRENCY
========================= */

function formatCurrency(value) {

    return "₹" +
        Number(value || 0)
            .toLocaleString(
                "en-IN",
                {
                    minimumFractionDigits: 2,
                    maximumFractionDigits: 2
                }
            );
}


/* =========================
   SECURITY
========================= */

function escapeHtml(value) {

    return String(value ?? "")
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#039;");
}


function escapeAttribute(value) {

    return String(value ?? "")
        .replace(/&/g, "&amp;")
        .replace(/"/g, "&quot;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;");
}


/* =========================
   FILTER EVENTS
========================= */

searchInput.addEventListener(
    "input",
    renderExpenses
);

filterCategory.addEventListener(
    "change",
    renderExpenses
);

filterMonth.addEventListener(
    "change",
    renderExpenses
);


/* =========================
   LOGOUT
========================= */

document.getElementById("logoutBtn").addEventListener("click", async function () {
    try {
        await fetch(`${BASE_URL}/logout`, {
            method: "POST",
            credentials: "same-origin"
        });
    } finally {
        redirectToLogin();
    }
});


/* =========================
   START APPLICATION
========================= */

async function initializeExpensesPage() {
    await loadCategories();
    await loadExpenses();
}

initializeExpensesPage();
