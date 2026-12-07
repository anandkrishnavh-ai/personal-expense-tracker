<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    if (session == null || session.getAttribute("userId") == null) {
        response.sendRedirect(request.getContextPath() + "/login.html");
        return;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Expense Tracker - Dashboard</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/dashboard.css">

<style>
  /* Dashboard module links - keeps the existing dashboard design */
  .feature-card-link {
    display: block;
    color: inherit;
    text-decoration: none;
    transition: transform 0.18s ease, box-shadow 0.18s ease;
  }

  .feature-card-link:hover {
    transform: translateY(-2px);
    box-shadow: 0 7px 22px rgba(15, 23, 42, 0.08);
  }

  .feature-card-link button {
    cursor: pointer;
  }

  .dashboard-module-actions {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    margin-top: 10px;
  }

  .dashboard-module-actions .module-btn {
    display: inline-block;
    border: none;
    background: #eef2f7;
    color: #475569;
    padding: 8px 12px;
    border-radius: 7px;
    font-size: 13px;
    text-decoration: none;
  }

  .dashboard-module-actions .module-btn.primary {
    background: #2563eb;
    color: white;
  }

  .category-section-action {
    color: #2563eb;
    font-size: 13px;
    font-weight: 600;
    text-decoration: none;
  }

  .category-section-action:hover {
    text-decoration: underline;
  }

  .quick-action {
    cursor: pointer;
  }
</style>
</head>

<body>

<div class="app">

  <!-- SIDEBAR -->
  <aside class="sidebar">

    <div class="logo">
      <div class="logo-icon">₹</div>
      <div>
        <h2>ExpenseTrack</h2>
        <span>Finance Manager</span>
      </div>
    </div>

    <nav class="sidebar-nav">

      <p class="nav-title">MAIN</p>

      <a href="${pageContext.request.contextPath}/dashboard" class="nav-item active">
        <span>🏠</span>
        Dashboard
      </a>

      <a href="expenses.html" class="nav-item">
        <span>💸</span>
        Expenses
      </a>

      <a href="history.html" class="nav-item">
        <span>📜</span>
        History
      </a>

      <p class="nav-title">MANAGEMENT</p>

      <a href="income.html" class="nav-item">
        <span>💰</span>
        Income
      </a>

      <a href="loans.html" class="nav-item">
        <span>🏦</span>
        Loans &amp; Debts
      </a>

      <a href="categories.html" class="nav-item">
        <span>🏷️</span>
        Categories
      </a>

      <p class="nav-title">ANALYSIS</p>

      <a href="reports.html" class="nav-item">
        <span>📊</span>
        Reports
      </a>

      <p class="nav-title">ACCOUNT</p>

      <a href="profile.html" class="nav-item">
        <span>👤</span>
        Profile
      </a>

      <a href="settings.html" class="nav-item">
        <span>⚙️</span>
        Settings
      </a>

    </nav>

    <div class="sidebar-bottom">
      <button id="logoutBtn" class="logout-btn">
        🚪 Logout
      </button>
    </div>

  </aside>


  <!-- MAIN CONTENT -->
  <main class="main-content">

    <!-- TOP HEADER -->
    <header class="main-header">

      <div>
        <h1>Dashboard</h1>
        <p>Manage your personal finances easily.</p>
      </div>

      <div class="user-area">

        <div class="notification">🔔</div>

        <div class="user-info">

          <div class="avatar">A</div>

          <div>
            <strong id="usernameDisplay">User</strong>
            <span>Personal Account</span>
          </div>

        </div>

      </div>

    </header>


    <!-- DASHBOARD -->
    <section class="dashboard-section">

      <!-- WELCOME -->
      <div class="welcome">

        <div>
          <h2>Financial Overview</h2>
          <p>Here's what's happening with your money.</p>
        </div>

        <a
          href="expenses.html"
          class="primary-action"
          style="text-decoration:none;"
        >
          + Add Expense
        </a>

      </div>


      <!-- SUMMARY CARDS -->
      <div class="stats-grid">
      
      
      <div class="stat-card">
  <div class="stat-icon income-icon">💵</div>
  <div>
    <span>Additional Income</span>
    <strong id="additionalIncomeValue">₹0</strong>
  </div>
</div>

        <div class="stat-card">
          <div class="stat-icon salary-icon">₹</div>

          <div>
            <span>Monthly Salary</span>
            <strong id="salaryValue">₹0</strong>
          </div>
        </div>


        <div class="stat-card">
          <div class="stat-icon budget-icon">🎯</div>

          <div>
            <span>Monthly Budget</span>
            <strong id="budgetValue">₹0</strong>
          </div>
        </div>


        <div class="stat-card">
          <div class="stat-icon spent-icon">💸</div>

          <div>
            <span>Total Spent</span>
            <strong id="spentValue">₹0</strong>
          </div>
        </div>


        <div class="stat-card">
          <div class="stat-icon savings-icon">💰</div>

          <div>
            <span>Savings</span>
            <strong id="savingsValue">₹0</strong>
          </div>
        </div>

      </div>


      <!-- SALARY + BUDGET -->
      <div class="two-column">

        <section class="card">

          <div class="card-header">

            <div>
              <h3>Monthly Salary</h3>
              <p>Set your monthly income</p>
            </div>

          </div>

          <div class="input-row">

            <input
              type="number"
              id="salaryInput"
              placeholder="e.g. 40000"
              min="0"
            >

            <button id="setSalaryBtn" class="save-btn">
              Save
            </button>

          </div>

        </section>


        <section class="card">

          <div class="card-header">

            <div>
              <h3>Monthly Budget</h3>
              <p>Set your spending limit</p>
            </div>

          </div>

          <div class="input-row">

            <input
              type="number"
              id="budgetInput"
              placeholder="e.g. 15000"
              min="0"
            >

            <button id="setBudgetBtn" class="save-btn">
              Save
            </button>

          </div>

        </section>

      </div>


      <!-- BUDGET PROGRESS -->
      <section class="card budget-overview">

        <div class="card-header">

          <div>
            <h3>Budget Overview</h3>
            <p>Track your spending against your monthly budget.</p>
          </div>

          <strong id="remainingValue">₹0 remaining</strong>

        </div>

        <div class="budget-progress">

          <div class="progress-bar">

            <div
              class="progress-fill"
              id="progressFill">
            </div>

          </div>

          <div class="progress-labels">
            <span>Spent</span>
            <span>Budget</span>
          </div>

        </div>

      </section>







      <!-- RECENT EXPENSES -->
      <section class="card" id="history">

        <div class="card-header">

          <div>
            <h3>Recent Expenses</h3>
            <p>Your latest transactions.</p>
          </div>

          <a
            href="expenses.html"
            class="view-all"
          >
            View All →
          </a>

        </div>


        <div class="table-container">

          <table class="expense-table">

            <thead>

              <tr>
                <th>Title</th>
                <th>Category</th>
                <th>Amount</th>
                <th>Date</th>
                <th></th>
              </tr>

            </thead>


            <tbody id="expenseTableBody">
              <!-- dashboard.js inserts rows -->
            </tbody>

          </table>

        </div>


        <p id="emptyMessage" class="empty-message">
          No expenses added yet.
        </p>

      </section>


      <!-- CATEGORY OVERVIEW -->
      <section class="card" id="categories">

        <div class="card-header">

          <div>
            <h3>Expense Categories</h3>
            <p>Understand where your money is going.</p>
          </div>

          <a
            href="categories.html"
            class="category-section-action"
          >
            Manage Categories →
          </a>

        </div>


<div class="category-grid" id="categoryGrid">
    <div class="category-item">
        <span>🍔</span>
        <div>
            <strong>Food</strong>
            <small>Loading monthly spending...</small>
        </div>
    </div>

    <div class="category-item">
        <span>🚌</span>
        <div>
            <strong>Transport</strong>
            <small>Loading monthly spending...</small>
        </div>
    </div>

    <div class="category-item">
        <span>💡</span>
        <div>
            <strong>Bills</strong>
            <small>Loading monthly spending...</small>
        </div>
    </div>

    <div class="category-item">
        <span>🛍️</span>
        <div>
            <strong>Shopping</strong>
            <small>Loading monthly spending...</small>
        </div>
    </div>
</div>

       
      </section>


      <!-- APPLICATION MODULES -->
      <section class="feature-grid">

        <a href="income.html" class="feature-card feature-card-link">

          <span>💰</span>

          <h3>Income Management</h3>

          <p>
            Manage salary, freelance income and other sources of income.
          </p>

          <div class="dashboard-module-actions">
            <span class="module-btn primary">
              Open Income →
            </span>
          </div>

        </a>


        <a href="loans.html" class="feature-card feature-card-link">

          <span>🏦</span>

          <h3>Loans &amp; Debts</h3>

          <p>
            Track loans, repayments, outstanding amounts and due dates.
          </p>

          <div class="dashboard-module-actions">
            <span class="module-btn primary">
              Open Loans →
            </span>
          </div>

        </a>


        <a href="reports.html" class="feature-card feature-card-link">

          <span>📊</span>

          <h3>Financial Reports</h3>

          <p>
            View spending patterns, savings and monthly financial reports.
          </p>

          <div class="dashboard-module-actions">
            <span class="module-btn primary">
              Open Reports →
            </span>
          </div>

        </a>


        <a href="profile.html" class="feature-card feature-card-link">

          <span>👤</span>

          <h3>Profile</h3>

          <p>
            Manage your account information and financial preferences.
          </p>

          <div class="dashboard-module-actions">
            <span class="module-btn primary">
              Open Profile →
            </span>
          </div>

        </a>

      </section>


      <!-- ACCOUNT SETTINGS SUMMARY -->
      <section class="card">

        <div class="card-header">

          <div>
            <h3>Settings</h3>
            <p>Application preferences.</p>
          </div>

          <a
            href="settings.html"
            class="category-section-action"
          >
            Open Settings →
          </a>

        </div>


        <div class="settings-row">

          <span>Currency</span>

          <strong>
            Indian Rupee (₹)
          </strong>

        </div>


        <div class="settings-row">

          <span>Account Type</span>

          <strong>
            Personal Account
          </strong>

        </div>

      </section>

    </section>


    <footer>
      © 2026 Personal Expense Tracker &amp; Budget Management System
    </footer>

  </main>

</div>

<script>
    window.APP_CONTEXT = "${pageContext.request.contextPath}";
</script>
<script src="${pageContext.request.contextPath}/dashboard.js"></script>

</body>
</html>

