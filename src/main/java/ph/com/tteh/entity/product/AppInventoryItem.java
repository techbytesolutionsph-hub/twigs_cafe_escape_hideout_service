package ph.com.tteh.entity.product;

import jakarta.persistence.*;
import lombok.*;
import ph.com.tteh.entity.common.AuditableEntity;
import ph.com.tteh.entity.user.AppBranch;
import ph.com.tteh.enums.product.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "tteh_app_pos_inventory_item")
@NoArgsConstructor
@AllArgsConstructor
public class AppInventoryItem extends AuditableEntity {

    /* Item Information */
    @Column(name = "item_name")
    private String itemName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id")
    private AppBranch branch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private AppCategory category;

    @Column(name = "invoice_number")
    private String invoiceNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "storage_location")
    private InventoryStorageLocation storageLocation;

    @Enumerated(EnumType.STRING)
    @Column(name = "inventory_handling_area")
    private InventoryHandlingArea inventoryHandlingArea;

    @Column(name = "sku")
    private String sku;

    @Column(name = "barcode")
    private String barcode;

    @Column(name = "description", length = 500)
    private String description;


    /* Inventory Settings */
    @Enumerated(EnumType.STRING)
    @Column(name = "inventory_unit")
    private InventoryUnit inventoryUnit;

    @Column(name = "opening_stock", precision = 12, scale = 3)
    private BigDecimal openingStock = BigDecimal.ZERO;

    @Column(name = "maximum_stock", precision = 12, scale = 3)
    private BigDecimal maximumStock;

    @Column(name = "low_stock", precision = 12, scale = 3)
    private BigDecimal lowStock = BigDecimal.ZERO;

    @Column(name = "total_stock", precision = 12, scale = 3)
    private BigDecimal totalStock = BigDecimal.ZERO;

    @Column(name = "unit_price", precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "expiration_date")
    private LocalDate expirationDate;

    /* Inventory Characteristics */
    @Column(name = "is_perishable")
    private Boolean isPerishable = false;


    /* Supplier Information */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "preferred_supplier_id")
    private AppSupplier preferredSupplier;

    @Enumerated(EnumType.STRING)
    @Column(name = "purchase_unit")
    private InventoryUnit purchaseUnit;

    @Column(name = "purchase_quantity", precision = 12, scale = 2)
    private BigDecimal purchaseQuantity;

    @Column(name = "purchase_unit_cost", precision = 12, scale = 2)
    private BigDecimal purchaseUnitCost;

    @Enumerated(EnumType.STRING)
    @Column(name = "conversion_unit")
    private InventoryUnit conversionUnit;

    @Column(name = "conversion_quantity", precision = 12, scale = 2)
    private BigDecimal conversionQuantity;

    @Column(name = "conversion_unit_cost", precision = 12, scale = 2)
    private BigDecimal conversionUnitCost;

    /* Item Image */
    @Column(name = "item_link")
    private String itemLink;

    @Column(name = "item_filename")
    private String itemFilename;


    /* Item Status and indicator */
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private ItemStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "inv_stock_status")
    private InventoryStockStatus inventoryStockStatus;

    @Column(name = "track_stock")
    private Boolean trackStock = false;

    @Column(name = "track_expiration")
    private Boolean trackExpiration = false;

    @OneToMany(mappedBy = "inventoryItem", fetch = FetchType.LAZY)
    private List<AppInventoryWeeklyStock> weeklyStockRecords = new ArrayList<>();

    @OneToMany(mappedBy = "inventoryItem", fetch = FetchType.LAZY)
    private List<AppStockAdjustment> stockAdjustments = new ArrayList<>();

}
