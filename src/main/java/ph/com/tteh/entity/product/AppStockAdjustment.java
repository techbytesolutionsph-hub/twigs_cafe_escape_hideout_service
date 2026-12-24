package ph.com.tteh.entity.product;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ph.com.tteh.entity.common.AuditableEntity;
import ph.com.tteh.entity.user.AppBranch;
import ph.com.tteh.enums.product.InventoryUnit;
import ph.com.tteh.enums.product.StockAdjustmentReason;
import ph.com.tteh.enums.product.StockAdjustmentType;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "tteh_app_pos_stock_adjustments")
@NoArgsConstructor
@AllArgsConstructor
public class AppStockAdjustment extends AuditableEntity {

    @Column(nullable = false)
    private LocalDate adjustmentDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StockAdjustmentType adjustmentType;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal quantity;

    /* Inventory Settings */
    @Enumerated(EnumType.STRING)
    @Column(name = "inventory_unit")
    private InventoryUnit inventoryUnit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private StockAdjustmentReason reason;

    @Column(columnDefinition = "TEXT")
    private String remarks;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id")
    private AppBranch branch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inventory_item_id", nullable = false)
    private AppInventoryItem inventoryItem;
}
