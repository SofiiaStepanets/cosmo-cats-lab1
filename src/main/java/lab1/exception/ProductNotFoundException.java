package lab1.exception;

import lombok.Getter;

@Getter
public class ProductNotFoundException extends RuntimeException {

    private final Long productId;

    public ProductNotFoundException(Long productId) {
        super("Product with id " + productId + " not found.");
        this.productId = productId;
    }
}
