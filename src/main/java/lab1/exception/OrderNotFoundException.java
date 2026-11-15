package lab1.exception;

import lombok.Getter;

@Getter
public class OrderNotFoundException extends RuntimeException {

    private final Long orderId;
    private final String naturalOrderId;

    public OrderNotFoundException(Long orderId) {
        super("Order with id " + orderId + " not found.");
        this.orderId = orderId;
        this.naturalOrderId = null;
    }

    public OrderNotFoundException(String naturalOrderId) {
        super("Order " + naturalOrderId + " not found.");
        this.orderId = null;
        this.naturalOrderId = naturalOrderId;
    }
}
