package lab1.repository.projection;

import java.math.BigDecimal;

/** Short product view: id, name and price only. */
public interface ProductSummaryView {

    Long getId();

    String getName();

    BigDecimal getPrice();
}
