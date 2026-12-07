package servlet;

import jakarta.servlet.ServletContext;
import repository.UserRepository;
import repository.ExpenseRepository;
import repository.IncomeRepository;
import repository.LoanRepository;
import repository.CategoryRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class AppContext {

    public static final String USER_REPOSITORY = "userRepository";
    public static final String EXPENSE_REPOSITORY = "expenseRepository";
    public static final String INCOME_REPOSITORY = "incomeRepository";
    public static final String LOAN_REPOSITORY = "loanRepository";
    public static final String CATEGORY_REPOSITORY = "categoryRepository";

    public static void initialize(ServletContext context) throws Exception {

        String configuredPath = System.getenv("EXPENSE_TRACKER_DATA_DIR");

        if (configuredPath == null || configuredPath.isBlank()) {
            configuredPath = context.getInitParameter("dataDirectory");
        }

        Path dataDir;

        if (configuredPath != null && !configuredPath.trim().isEmpty()) {
            dataDir = Paths.get(configuredPath.trim());
        } else {
            dataDir = Paths.get(System.getProperty("user.home"),
                    "Documents", "personal-expense-tracker",
                    "back end", "data");
        }

        Files.createDirectories(dataDir);

        context.setAttribute(USER_REPOSITORY,
                new UserRepository(dataDir.resolve("users.json")));

        context.setAttribute(EXPENSE_REPOSITORY,
                new ExpenseRepository(dataDir.resolve("expenses.json")));

        context.setAttribute(INCOME_REPOSITORY,
                new IncomeRepository(dataDir.resolve("income.json")));

        context.setAttribute(LOAN_REPOSITORY,
                new LoanRepository(dataDir.resolve("loans.json")));

        context.setAttribute(CATEGORY_REPOSITORY,
                new CategoryRepository(dataDir.resolve("categories.json")));

        context.log("Expense Tracker repositories initialized at: " + dataDir);
    }
}
