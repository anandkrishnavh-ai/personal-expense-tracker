package repository;

import com.fasterxml.jackson.core.type.TypeReference;
import exception.InvalidUserException;
import model.User;
import storage.JsonStorage;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public class UserRepository {

    private final JsonStorage<User> storage;

    public UserRepository(Path filePath) {
        this.storage = new JsonStorage<>(filePath, new TypeReference<List<User>>() {});
    }

    public Optional<User> findById(int id) {
        return storage.executeRead(users ->
                users.stream().filter(u -> u.getId() == id).findFirst()
        );
    }

    public Optional<User> findByUsername(String username) {
        if (username == null) return Optional.empty();
        String trimmed = username.trim();
        return storage.executeRead(users ->
                users.stream().filter(u -> u.getUsername() != null && u.getUsername().equalsIgnoreCase(trimmed)).findFirst()
        );
    }

    public List<User> findAll() {
        return storage.loadAll();
    }

    public User save(User user) throws InvalidUserException {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        return storage.executeWrite(users -> {
            String checkUsername = user.getUsername() != null ? user.getUsername().trim() : "";
            for (User u : users) {
                if (u.getUsername() != null && u.getUsername().equalsIgnoreCase(checkUsername) && u.getId() != user.getId()) {
                    throw new InvalidUserException("Username already exists");
                }
            }

            if (user.getId() <= 0) {
                int nextId = users.stream().mapToInt(User::getId).max().orElse(0) + 1;
                user.setId(nextId);
                users.add(user);
            } else {
                boolean replaced = false;
                for (int i = 0; i < users.size(); i++) {
                    if (users.get(i).getId() == user.getId()) {
                        users.set(i, user);
                        replaced = true;
                        break;
                    }
                }
                if (!replaced) {
                    users.add(user);
                }
            }
            return user;
        });
    }

    public boolean updateProfile(String username, double salary, double budget) {
        if (username == null) return false;
        String trimmed = username.trim();
        return storage.executeWrite(users -> {
            for (User u : users) {
                if (u.getUsername() != null && u.getUsername().equalsIgnoreCase(trimmed)) {
                    u.setSalary(salary);
                    u.setBudget(budget);
                    return true;
                }
            }
            return false;
        });
    }

    public boolean updateProfileById(int userId, double salary, double budget) {
        return storage.executeWrite(users -> {
            for (User user : users) {
                if (user.getId() == userId) {
                    user.setSalary(salary);
                    user.setBudget(budget);
                    return true;
                }
            }
            return false;
        });
    }
}
