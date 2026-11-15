package lab1.exception;

import lombok.Getter;

@Getter
public class CategoryAlreadyExistsException extends RuntimeException {

    private final String categoryName;

    public CategoryAlreadyExistsException(String categoryName) {
        super("Category '" + categoryName + "' already exists.");
        this.categoryName = categoryName;
    }
}
