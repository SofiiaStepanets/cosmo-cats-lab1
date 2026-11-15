package lab1.controller;

import lab1.dto.DeliveryInfoDTO;
import lab1.service.DeliveryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/delivery")
public class DeliveryController {

    private final DeliveryService deliveryService;

    public DeliveryController(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    @GetMapping("/{orderId}")
    public DeliveryInfoDTO getDeliveryInfo(@PathVariable Long orderId) {
        return deliveryService.getDeliveryInfo(orderId);
    }
}
