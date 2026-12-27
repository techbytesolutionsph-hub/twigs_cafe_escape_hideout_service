package ph.com.tteh.entity.pos;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ph.com.tteh.entity.common.BaseEntity;
import ph.com.tteh.enums.pos.TaxType;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(
        name = "tteh_app_pos_trm_transaction_items",
        indexes = {
                @Index(name = "idx_pos_item_transaction", columnList = "transaction_id"),
                @Index(name = "idx_pos_item_product", columnList = "product_id")
        }
)
@NoArgsConstructor
@AllArgsConstructor
public class AppPosTransactionItem extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_id", nullable = false)
    private AppPosTransaction transaction;

    @Column(name = "transaction_item_id")
    private Long transactionItemId;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "variant_name", length = 150)
    private String variantName;

    @Column(name = "quantity", precision = 12, scale = 3, nullable = false)
    private BigDecimal quantity;

    @Column(name = "unit_price", precision = 15, scale = 2, nullable = false)
    private BigDecimal unitPrice;

    @Enumerated(EnumType.STRING)
    @Column(name = "tax_type", nullable = false, length = 30)
    private TaxType taxType;

    @Column(name = "gross_amount", precision = 15, scale = 2)
    private BigDecimal grossAmount = BigDecimal.ZERO;

    @Column(name = "discount_amount", precision = 15, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(name = "net_amount", precision = 15, scale = 2)
    private BigDecimal netAmount = BigDecimal.ZERO;
}
