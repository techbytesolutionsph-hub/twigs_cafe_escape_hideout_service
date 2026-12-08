package ph.com.tteh.entity.product;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ph.com.tteh.entity.common.BaseEntity;
import ph.com.tteh.enums.product.ItemStatus;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "tteh_app_pos_product_variant")
@NoArgsConstructor
@AllArgsConstructor
public class AppProductVariant extends BaseEntity {

    @Column(name = "variant_name", nullable = false)
    private String variantName;

    @Column(name = "selling_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal sellingPrice;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ItemStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private AppProduct product;
}
