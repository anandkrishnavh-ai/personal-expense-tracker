package repository;

import com.fasterxml.jackson.core.type.TypeReference;
import model.Category;
import storage.JsonStorage;

import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class CategoryRepository {

    private final JsonStorage<Category> storage;

    public CategoryRepository(Path filePath) {
        this.storage = new JsonStorage<>(filePath, new TypeReference<List<Category>>() {});
    }

    public List<Category> findByUserId(int userId) {
        return storage.executeRead(categories ->
                categories.stream()
                        .filter(c -> c.getUserId() == userId)
                        .sorted(Comparator.comparing(c -> c.getName() != null ? c.getName().toLowerCase() : ""))
                        .collect(Collectors.toList())
        );
    }

    public Optional<Category> findById(int id) {
        return storage.executeRead(categories ->
                categories.stream().filter(c -> c.getId() == id).findFirst()
        );
    }

    public Category save(Category category) {
        if (category == null) {
            throw new IllegalArgumentException("Category cannot be null");
        }
        return storage.executeWrite(categories -> {
            String checkName = category.getName() != null ? category.getName().trim() : "";
            for (Category c : categories) {
                if (c.getUserId() == category.getUserId() &&
                        c.getName() != null &&
                        c.getName().equalsIgnoreCase(checkName) &&
                        c.getId() != category.getId()) {
                    throw new IllegalArgumentException("Category already exists");
                }
            }

            if (category.getId() <= 0) {
                int nextId = categories.stream().mapToInt(Category::getId).max().orElse(0) + 1;
                category.setId(nextId);
                categories.add(category);
            } else {
                boolean replaced = false;
                for (int i = 0; i < categories.size(); i++) {
                    if (categories.get(i).getId() == category.getId()) {
                        categories.set(i, category);
                        replaced = true;
                        break;
                    }
                }
                if (!replaced) {
                    categories.add(category);
                }
            }
            return category;
        });
    }

    public boolean deleteByIdAndUserId(int id, int userId) {
        return storage.executeWrite(categories ->
                categories.removeIf(c -> c.getId() == id && c.getUserId() == userId)
        );
    }

    public List<Category> findAll() {
        return storage.loadAll();
    }
}
