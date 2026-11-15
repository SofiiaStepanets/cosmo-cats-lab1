package lab1.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class DeliveryInfoDTO {
    private Long orderId;
    private String status;
    private String carrier;
    private LocalDate estimatedDelivery;
}
