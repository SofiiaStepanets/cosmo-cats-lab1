package lab1.exception;

import lombok.Getter;

@Getter
public class CategoryInUseException extends RuntimeException {

    private final Long categoryId;

    public CategoryInUseException(Long categoryId) {
        super("Category with id " + categoryId + " still has products and cannot be deleted.");
        this.categoryId = categoryId;
    }
}
