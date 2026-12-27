package ph.com.tteh.entity.pos;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ph.com.tteh.entity.common.BaseEntity;
import ph.com.tteh.enums.pos.DiscountType;
import ph.com.tteh.enums.pos.DiscountValueType;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "tteh_app_pos_trm_transaction_discounts")
@NoArgsConstructor
@AllArgsConstructor
public class AppPosTransactionDiscount extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_id", nullable = false)
    private AppPosTransaction transaction;

    @Enumerated(EnumType.STRING)
    @Column(name = "discount_type", nullable = false, length = 40)
    private DiscountType discountType;

    @Enumerated(EnumType.STRING)
    @Column(name = "value_type", nullable = false, length = 30)
    private DiscountValueType valueType;

    @Column(name = "discount_value", precision = 12, scale = 4)
    private BigDecimal discountValue;

    @Column(name = "discount_amount", precision = 15, scale = 2, nullable = false)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(name = "customer_name", length = 200)
    private String customerName;

    @Column(name = "customer_id_number", length = 100)
    private String customerIdNumber;

    @OneToMany(
            mappedBy = "discount",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<AppPosTransactionDiscountItem> items = new ArrayList<>();

    public void addItem(AppPosTransactionDiscountItem item) {
        items.add(item);
        item.setDiscount(this);
    }
}
