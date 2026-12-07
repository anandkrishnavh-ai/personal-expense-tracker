package model;

import exception.InvalidAmountException;

import java.time.LocalDate;

public class Loan {

    private int id;
    private int userId;
    private String loanType;
    private String person;
    private double amount;
    private LocalDate loanDate;
    private LocalDate dueDate;
    private String description;
    private String status;

    public Loan() {
        this.status = "Pending";
    }

    public Loan(int userId,
                String loanType,
                String person,
                double amount,
                LocalDate loanDate,
                LocalDate dueDate,
                String description)
            throws InvalidAmountException {

        this.userId = userId;
        this.setLoanType(loanType);
        this.setPerson(person);
        this.setAmount(amount);
        this.setLoanDate(loanDate);
        this.dueDate = dueDate;
        this.description = description;
        this.status = "Pending";
    }

    public Loan(int id,
                int userId,
                String loanType,
                String person,
                double amount,
                LocalDate loanDate,
                LocalDate dueDate,
                String description,
                String status)
            throws InvalidAmountException {

        this(userId, loanType, person, amount, loanDate, dueDate, description);
        this.id = id;
        if (status != null) {
            this.setStatus(status);
        }
    }

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public String getLoanType() {
        return loanType;
    }

    public String getPerson() {
        return person;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDate getLoanDate() {
        return loanDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public void setLoanType(String loanType) {

        if (loanType == null ||
                (!loanType.equals("Borrowed")
                        && !loanType.equals("Lent"))) {

            throw new IllegalArgumentException(
                    "Loan type must be Borrowed or Lent"
            );
        }

        this.loanType = loanType;
    }

    public void setPerson(String person) {

        if (person == null || person.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Person or source cannot be empty"
            );
        }

        this.person = person.trim();
    }

    public void setAmount(double amount)
            throws InvalidAmountException {

        if (amount <= 0) {

            throw new InvalidAmountException(
                    "Loan amount must be greater than zero"
            );
        }

        this.amount = amount;
    }

    public void setLoanDate(LocalDate loanDate) {

        if (loanDate == null) {

            throw new IllegalArgumentException(
                    "Loan date cannot be empty"
            );
        }

        this.loanDate = loanDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setStatus(String status) {

        if (status == null ||
                (!status.equals("Pending")
                        && !status.equals("Paid"))) {

            throw new IllegalArgumentException(
                    "Status must be Pending or Paid"
            );
        }

        this.status = status;
    }
}
