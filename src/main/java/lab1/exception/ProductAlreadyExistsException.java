package lab1.exception;

import lombok.Getter;

@Getter
public class ProductAlreadyExistsException extends RuntimeException {

    private final String productName;
    private final String categoryName;

    public ProductAlreadyExistsException(String productName, String categoryName) {
        super("Product '" + productName + "' already exists in category '" + categoryName + "'.");
        this.productName = productName;
        this.categoryName = categoryName;
    }
}
