package lab1.exception;

import lombok.Getter;

@Getter
public class CategoryNotFoundException extends RuntimeException {

    private final Long categoryId;
    private final String categoryName;

    public CategoryNotFoundException(String categoryName) {
        super("Category '" + categoryName + "' not found.");
        this.categoryId = null;
        this.categoryName = categoryName;
    }

    public CategoryNotFoundException(Long categoryId) {
        super("Category with id " + categoryId + " not found.");
        this.categoryId = categoryId;
        this.categoryName = null;
    }
}
