package ph.com.tteh.entity.pos;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ph.com.tteh.entity.common.AuditableEntity;
import ph.com.tteh.entity.user.AppBranch;
import ph.com.tteh.enums.pos.OrderStatus;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "tteh_app_pos_trm_order")
@NoArgsConstructor
@AllArgsConstructor
public class AppPosOrder extends AuditableEntity {

    @Column(name = "order_no", unique = true)
    private Long orderNo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id", nullable = false)
    private AppBranch branch;

    @Column(name = "customer_name", length = 150)
    private String customerName;

    @Column(name = "customer_contact", length = 50)
    private String customerContact;

    @Column(name = "table_number", length = 50)
    private String tableNumber;

    @Column(name = "subtotal", precision = 12, scale = 2, nullable = false)
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Column(name = "discount", precision = 12, scale = 2, nullable = false)
    private BigDecimal discount = BigDecimal.ZERO;

    @Column(name = "total", precision = 12, scale = 2, nullable = false)
    private BigDecimal total = BigDecimal.ZERO;

    @Column(name = "order_remarks", length = 500)
    private String orderRemarks;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 30, nullable = false)
    private OrderStatus status = OrderStatus.PENDING;

    @OneToMany(
            mappedBy = "order",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<AppPosOrderItem> items = new ArrayList<>();

    public void addItem(AppPosOrderItem item) {
        items.add(item);
        item.setOrder(this);
    }

    public void removeItem(AppPosOrderItem item) {
        items.remove(item);
        item.setOrder(null);
    }

}
