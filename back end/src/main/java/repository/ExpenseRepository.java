package repository;

import com.fasterxml.jackson.core.type.TypeReference;
import model.Expense;
import storage.JsonStorage;

import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ExpenseRepository {

    private final JsonStorage<Expense> storage;

    public ExpenseRepository(Path filePath) {
        this.storage = new JsonStorage<>(filePath, new TypeReference<List<Expense>>() {});
    }

    public List<Expense> findByUserId(int userId) {
        return storage.executeRead(expenses ->
                expenses.stream()
                        .filter(e -> e.getUserId() == userId)
                        .sorted(Comparator.comparing(Expense::getDate, Comparator.nullsLast(Comparator.reverseOrder()))
                                .thenComparing(Expense::getId, Comparator.reverseOrder()))
                        .collect(Collectors.toList())
        );
    }

    public Optional<Expense> findById(int id) {
        return storage.executeRead(expenses ->
                expenses.stream().filter(e -> e.getId() == id).findFirst()
        );
    }

    public Expense save(Expense expense) {
        if (expense == null) {
            throw new IllegalArgumentException("Expense cannot be null");
        }
        return storage.executeWrite(expenses -> {
            if (expense.getId() <= 0) {
                int nextId = expenses.stream().mapToInt(Expense::getId).max().orElse(0) + 1;
                expense.setId(nextId);
                expenses.add(expense);
            } else {
                boolean replaced = false;
                for (int i = 0; i < expenses.size(); i++) {
                    if (expenses.get(i).getId() == expense.getId()) {
                        expenses.set(i, expense);
                        replaced = true;
                        break;
                    }
                }
                if (!replaced) {
                    expenses.add(expense);
                }
            }
            return expense;
        });
    }

    public boolean update(Expense expense) {
        if (expense == null || expense.getId() <= 0) return false;
        return storage.executeWrite(expenses -> {
            for (int i = 0; i < expenses.size(); i++) {
                Expense e = expenses.get(i);
                if (e.getId() == expense.getId() && e.getUserId() == expense.getUserId()) {
                    expenses.set(i, expense);
                    return true;
                }
            }
            return false;
        });
    }

    public boolean deleteByIdAndUserId(int id, int userId) {
        return storage.executeWrite(expenses ->
                expenses.removeIf(e -> e.getId() == id && e.getUserId() == userId)
        );
    }

    public List<Expense> findAll() {
        return storage.loadAll();
    }
}
