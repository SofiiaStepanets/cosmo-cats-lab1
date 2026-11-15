package lab1.exception;

public class CategoryNotFoundException extends RuntimeException {

    private final String categoryName;

    public CategoryNotFoundException(String categoryName) {
        super("Category '" + categoryName + "' not found.");
        this.categoryName = categoryName;
    }

    public String getCategoryName() {
        return categoryName;
    }
}
