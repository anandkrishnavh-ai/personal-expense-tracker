package model;

import exception.InvalidAmountException;

import java.time.LocalDate;

public class Income {

    private int id;
    private int userId;
    private String source;
    private double amount;
    private LocalDate date;
    private String description;

    // Constructors
    public Income() {
    }

    public Income(int userId, String source, double amount,
                  LocalDate date, String description)
            throws InvalidAmountException {

        this.userId = userId;
        this.setSource(source);
        this.setAmount(amount);
        this.date = date;
        this.description = description;
    }

    public Income(int id, int userId, String source, double amount,
                  LocalDate date, String description)
            throws InvalidAmountException {

        this(userId, source, amount, date, description);
        this.id = id;
    }

    // Getters
    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public String getSource() {
        return source;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getDescription() {
        return description;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public void setSource(String source) {

        if (source == null || source.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Income source cannot be empty"
            );
        }

        this.source = source.trim();
    }

    public void setAmount(double amount)
            throws InvalidAmountException {

        if (amount <= 0) {
            throw new InvalidAmountException(
                    "Income amount must be greater than zero"
            );
        }

        this.amount = amount;
    }

    public void setDate(LocalDate date) {

        if (date == null) {
            throw new IllegalArgumentException(
                    "Income date cannot be empty"
            );
        }

        this.date = date;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
