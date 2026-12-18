package ma.bench.datarest.entity;

import org.springframework.data.rest.core.config.Projection;

import java.math.BigDecimal;

@Projection(name = "compact", types = Item.class)
public interface ItemCompactProjection {
    Long getId();
    String getSku();
    String getName();
    BigDecimal getPrice();
    Integer getStock();
}
