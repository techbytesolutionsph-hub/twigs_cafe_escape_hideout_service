package ph.com.tteh.entity.product;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ph.com.tteh.entity.common.AuditableEntity;
import ph.com.tteh.entity.user.AppBranch;
import ph.com.tteh.enums.product.ItemStatus;
import ph.com.tteh.enums.product.ProductUnit;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "tteh_app_pos_inventory_item")
@NoArgsConstructor
@AllArgsConstructor
public class AppInventoryItem extends AuditableEntity {

    @Column(name = "item_name")
    private String itemName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private AppCategory category;

    @Column(name = "sku")
    private String sku;

    @Enumerated(EnumType.STRING)
    @Column(name = "item_unit", nullable = false)
    private ProductUnit itemUnit;

    @Column(name = "unit_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitCost;

    @Column(name = "expiration_date")
    private LocalDateTime expirationDate;

    @Column(name = "description", length = 500)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id")
    private AppBranch branch;

    @Column(name = "opening_stock", precision = 12, scale = 3)
    private BigDecimal openingStock = BigDecimal.ZERO;

    @Column(name = "low_stock", precision = 12, scale = 3)
    private BigDecimal lowStock = BigDecimal.ZERO;

    @Column(name = "total_stock", precision = 12, scale = 3)
    private BigDecimal totalStock = BigDecimal.ZERO;

    @Column(name = "item_link")
    private String itemLink;

    @Column(name = "item_filename")
    private String itemFilename;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ItemStatus status;

    @Column(name = "track_stock", nullable = false)
    private Boolean trackStock = true;

    @Column(name = "track_expiration", nullable = false)
    private Boolean trackExpiration = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "preferred_supplier_id")
    private AppSupplier preferredSupplier;


}
