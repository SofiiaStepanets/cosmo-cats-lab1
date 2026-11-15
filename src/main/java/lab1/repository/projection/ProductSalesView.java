package lab1.repository.projection;

/** Report projection: only product id, name and total quantity sold. */
public interface ProductSalesView {

    Long getProductId();

    String getProductName();

    Long getTotalQuantity();
}
