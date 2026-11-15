package lab1.exception;

public class CategoryAlreadyExistsException extends RuntimeException {

    private final String categoryName;

    public CategoryAlreadyExistsException(String categoryName) {
        super("Category '" + categoryName + "' already exists.");
        this.categoryName = categoryName;
    }

    public String getCategoryName() {
        return categoryName;
    }
}
