package model;

public class Category {

    private int id;
    private int userId;
    private String name;
    private String description;

    // Constructors
    public Category() {
    }

    public Category(int userId, String name, String description) {
        this.userId = userId;
        setName(name);
        setDescription(description);
    }

    public Category(int id, int userId, String name, String description) {
        this(userId, name, description);
        this.id = id;
    }

    // Getters
    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public String getName() {
        return name;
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

    public void setName(String name) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Category name cannot be empty"
            );
        }

        if (name.trim().length() > 50) {
            throw new IllegalArgumentException(
                    "Category name cannot exceed 50 characters"
            );
        }

        this.name = name.trim();
    }

    public void setDescription(String description) {

        if (description != null &&
                description.length() > 255) {
            throw new IllegalArgumentException(
                    "Category description cannot exceed 255 characters"
            );
        }

        this.description = description;
    }
}
