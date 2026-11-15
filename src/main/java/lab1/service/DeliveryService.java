package lab1.service;

import lab1.client.DeliveryClient;
import lab1.dto.DeliveryInfoDTO;
import lab1.exception.DeliveryInfoNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

/**
 * Integration with the 3rd-party delivery service. Upstream HTTP errors are translated
 * into our own exceptions here, so they don't leak to the controller and the API contract.
 */
@Service
public class DeliveryService {

    private final DeliveryClient deliveryClient;

    public DeliveryService(DeliveryClient deliveryClient) {
        this.deliveryClient = deliveryClient;
    }

    public DeliveryInfoDTO getDeliveryInfo(Long orderId) {
        try {
            return deliveryClient.getDeliveryInfo(orderId);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new DeliveryInfoNotFoundException(orderId);
        }
    }
}
