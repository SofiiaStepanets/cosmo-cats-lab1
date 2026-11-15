package lab1.exception;

public class DeliveryInfoNotFoundException extends RuntimeException {

    private final Long orderId;

    public DeliveryInfoNotFoundException(Long orderId) {
        super("Delivery information for order " + orderId + " not found.");
        this.orderId = orderId;
    }

    public Long getOrderId() {
        return orderId;
    }
}
