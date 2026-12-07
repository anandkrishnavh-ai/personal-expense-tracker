package repository;

import com.fasterxml.jackson.core.type.TypeReference;
import model.Income;
import storage.JsonStorage;

import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class IncomeRepository {

    private final JsonStorage<Income> storage;

    public IncomeRepository(Path filePath) {
        this.storage = new JsonStorage<>(filePath, new TypeReference<List<Income>>() {});
    }

    public List<Income> findByUserId(int userId) {
        return storage.executeRead(incomeList ->
                incomeList.stream()
                        .filter(i -> i.getUserId() == userId)
                        .sorted(Comparator.comparing(Income::getDate, Comparator.nullsLast(Comparator.reverseOrder()))
                                .thenComparing(Income::getId, Comparator.reverseOrder()))
                        .collect(Collectors.toList())
        );
    }

    public Optional<Income> findById(int id) {
        return storage.executeRead(incomeList ->
                incomeList.stream().filter(i -> i.getId() == id).findFirst()
        );
    }

    public Income save(Income income) {
        if (income == null) {
            throw new IllegalArgumentException("Income cannot be null");
        }
        return storage.executeWrite(incomeList -> {
            if (income.getId() <= 0) {
                int nextId = incomeList.stream().mapToInt(Income::getId).max().orElse(0) + 1;
                income.setId(nextId);
                incomeList.add(income);
            } else {
                boolean replaced = false;
                for (int i = 0; i < incomeList.size(); i++) {
                    if (incomeList.get(i).getId() == income.getId()) {
                        incomeList.set(i, income);
                        replaced = true;
                        break;
                    }
                }
                if (!replaced) {
                    incomeList.add(income);
                }
            }
            return income;
        });
    }

    public boolean deleteByIdAndUserId(int id, int userId) {
        return storage.executeWrite(incomeList ->
                incomeList.removeIf(i -> i.getId() == id && i.getUserId() == userId)
        );
    }

    public List<Income> findAll() {
        return storage.loadAll();
    }
}
