package lab1.exception;

import lombok.Getter;

@Getter
public class CategoryNotFoundException extends RuntimeException {

    private final String categoryName;

    public CategoryNotFoundException(String categoryName) {
        super("Category '" + categoryName + "' not found.");
        this.categoryName = categoryName;
    }
}
