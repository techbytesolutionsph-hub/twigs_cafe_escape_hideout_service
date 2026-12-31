package ph.com.tteh.entity.pos;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.*;
import ph.com.tteh.entity.common.BaseEntity;

@Getter
@Setter
@Entity
@Table(name = "tteh_app_pos_trm_transaction_return_item")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppPosTransactionReturnItem extends BaseEntity {

    @Column(name = "product_id")
    private Long productId;

    @Column(name = "product_name", nullable = false)
    private String productName;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "unit_price", precision = 12, scale = 2, nullable = false)
    private BigDecimal unitPrice;

    @Column(name = "total_amount", precision = 12, scale = 2, nullable = false)
    private BigDecimal totalAmount;

    @Column(name = "sellable", nullable = false)
    private Boolean sellable;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "transaction_return_id", nullable = false)
    private AppPosTransactionReturn transactionReturn;
}