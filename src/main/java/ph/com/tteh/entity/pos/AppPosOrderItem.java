package ph.com.tteh.entity.pos;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ph.com.tteh.entity.common.BaseEntity;
import ph.com.tteh.entity.product.AppProduct;
import ph.com.tteh.entity.product.AppProductVariant;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "tteh_app_pos_trm_order_item")
@NoArgsConstructor
@AllArgsConstructor
public class AppPosOrderItem extends BaseEntity {

    @Column(name = "product_name", length = 150, nullable = false)
    private String name;

    @Column(name = "variant_name", length = 100)
    private String variantName;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "unit_price", precision = 12, scale = 2, nullable = false)
    private BigDecimal unitPrice;

    @Column(name = "total", precision = 12, scale = 2, nullable = false)
    private BigDecimal total;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private AppPosOrder order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private AppProduct product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_variant_id")
    private AppProductVariant productVariant;
}
