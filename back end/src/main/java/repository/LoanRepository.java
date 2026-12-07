package repository;

import com.fasterxml.jackson.core.type.TypeReference;
import model.Loan;
import storage.JsonStorage;

import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class LoanRepository {

    private final JsonStorage<Loan> storage;

    public LoanRepository(Path filePath) {
        this.storage = new JsonStorage<>(filePath, new TypeReference<List<Loan>>() {});
    }

    public List<Loan> findByUserId(int userId) {
        return storage.executeRead(loans ->
                loans.stream()
                        .filter(l -> l.getUserId() == userId)
                        .sorted(Comparator.comparing(Loan::getLoanDate, Comparator.nullsLast(Comparator.reverseOrder()))
                                .thenComparing(Loan::getId, Comparator.reverseOrder()))
                        .collect(Collectors.toList())
        );
    }

    public Optional<Loan> findById(int id) {
        return storage.executeRead(loans ->
                loans.stream().filter(l -> l.getId() == id).findFirst()
        );
    }

    public Loan save(Loan loan) {
        if (loan == null) {
            throw new IllegalArgumentException("Loan cannot be null");
        }
        return storage.executeWrite(loans -> {
            if (loan.getId() <= 0) {
                int nextId = loans.stream().mapToInt(Loan::getId).max().orElse(0) + 1;
                loan.setId(nextId);
                loans.add(loan);
            } else {
                boolean replaced = false;
                for (int i = 0; i < loans.size(); i++) {
                    if (loans.get(i).getId() == loan.getId()) {
                        loans.set(i, loan);
                        replaced = true;
                        break;
                    }
                }
                if (!replaced) {
                    loans.add(loan);
                }
            }
            return loan;
        });
    }

    public boolean updateStatus(int id, int userId, String status) {
        return storage.executeWrite(loans -> {
            for (Loan l : loans) {
                if (l.getId() == id && l.getUserId() == userId) {
                    l.setStatus(status);
                    return true;
                }
            }
            return false;
        });
    }

    public boolean deleteByIdAndUserId(int id, int userId) {
        return storage.executeWrite(loans ->
                loans.removeIf(l -> l.getId() == id && l.getUserId() == userId)
        );
    }

    public List<Loan> findAll() {
        return storage.loadAll();
    }
}
