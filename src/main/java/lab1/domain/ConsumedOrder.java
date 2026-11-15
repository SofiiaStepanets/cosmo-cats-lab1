package lab1.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.NaturalId;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** An order received from Kafka (order-placed event). */
@Entity
@Table(name = "ConsumedOrders")
@Getter
@Setter
public class ConsumedOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ConsOrdersId")
    private Long consOrderId;

    @NaturalId
    @Column(name = "CatsNaturalOrderId")
    private String catsNaturalOrderId;

    @Column(name = "TotalAmount", precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "CatsNames")
    private String catsNames;

    /** Filled by the database (DEFAULT CURRENT_TIMESTAMP). */
    @Column(name = "WhenReceived", insertable = false, updatable = false)
    private LocalDateTime whenReceived;
}
