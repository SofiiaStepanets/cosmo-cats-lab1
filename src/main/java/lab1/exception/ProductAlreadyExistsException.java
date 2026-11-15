package lab1.exception;

public class ProductAlreadyExistsException extends RuntimeException {

    private final String productName;
    private final String categoryName;

    public ProductAlreadyExistsException(String productName, String categoryName) {
        super("Product '" + productName + "' already exists in category '" + categoryName + "'.");
        this.productName = productName;
        this.categoryName = categoryName;
    }

    public String getProductName() {
        return productName;
    }

    public String getCategoryName() {
        return categoryName;
    }
}
