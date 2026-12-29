package ph.com.tteh.entity.pos;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ph.com.tteh.entity.common.BaseEntity;
import ph.com.tteh.enums.pos.AppliesTo;
import ph.com.tteh.enums.pos.DiscountCategory;
import ph.com.tteh.enums.pos.DiscountType;
import ph.com.tteh.enums.pos.DiscountValueType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "tteh_app_pos_trm_transaction_discounts")
@NoArgsConstructor
@AllArgsConstructor
public class AppPosTransactionDiscount extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(name = "discount_type", nullable = false, length = 40)
    private DiscountType discountType;

    @Enumerated(EnumType.STRING)
    @Column(name = "value_type")
    private DiscountValueType valueType;

    @Column(name = "discount_value", precision = 12, scale = 4)
    private BigDecimal discountValue;

    @Column(name = "discount_amount", precision = 15, scale = 2, nullable = false)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "applies_to")
    private AppliesTo appliesTo;

    @Enumerated(EnumType.STRING)
    @Column(name = "discount_category")
    private DiscountCategory discountCategory;

    @Column(name = "customer_name", length = 200)
    private String customerName;

    @Column(name = "customer_id_number", length = 100)
    private String customerIdNumber;

    @Column(name = "customer_address")
    private String customerAddress;

    @Column(name = "customer_tin", length = 20)
    private String customerTin;

    @Column(name = "child_birthdate")
    private LocalDate childBirthDate;

    @Column(name = "verified_annual_income", precision = 12, scale = 4)
    private BigDecimal verifiedAnnualIncome;

    @Column(name = "bnpc_weekly_purchase", precision = 12, scale = 4)
    private BigDecimal bnpcWeeklyPurchases;

    @Column(name = "bnpc_four_kids_verified")
    private Boolean bnpcFourKindsVerified;

    @OneToMany(mappedBy = "discount", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AppPosTransactionDiscountItem> items = new ArrayList<>();

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_id", nullable = false)
    private AppPosTransaction transaction;

    public void addItem(AppPosTransactionDiscountItem item) {
        items.add(item);
        item.setDiscount(this);
    }
}
