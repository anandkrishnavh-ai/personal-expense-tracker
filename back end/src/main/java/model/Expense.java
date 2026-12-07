package model;

import exception.InvalidAmountException;

/**
 * An expense entry. All fields are private (encapsulation) -
 * amount can only be set through setAmount(), which validates it.
 */
public class Expense {

    private int id;
    private int userId;
    private String title;
    private double amount;
    private String category;
    private String date; // stored as yyyy-MM-dd

    public Expense() {
    }

    public Expense(String title, double amount, String category, String date) throws InvalidAmountException {
        this.title = title;
        setAmount(amount);
        this.category = category;
        this.date = date;
    }

    public Expense(int userId, String title, double amount, String category, String date) throws InvalidAmountException {
        this(title, amount, category, date);
        this.userId = userId;
    }

    public Expense(int id, int userId, String title, double amount, String category, String date) throws InvalidAmountException {
        this(userId, title, amount, category, date);
        this.id = id;
    }

    // --- Getters / setters (encapsulation) ---

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public double getAmount() {
        return amount;
    }

    /** Validates before assigning - this is where InvalidAmountException gets thrown. */
    public void setAmount(double amount) throws InvalidAmountException {
        if (amount <= 0) {
            throw new InvalidAmountException("Expense amount must be greater than zero");
        }
        this.amount = amount;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}
