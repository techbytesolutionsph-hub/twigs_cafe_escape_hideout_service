package ph.com.tteh.entity.product;

import jakarta.persistence.*;
import lombok.*;
import ph.com.tteh.entity.common.AuditableEntity;
import ph.com.tteh.entity.user.AppBranch;
import ph.com.tteh.enums.product.InventoryStorageLocation;
import ph.com.tteh.enums.product.ItemSource;
import ph.com.tteh.enums.product.ItemStatus;
import ph.com.tteh.enums.product.InventoryUnit;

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

    @Enumerated(EnumType.STRING)
    @Column(name = "item_source")
    private ItemSource itemSource;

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

    @Column(name = "low_stock", precision = 12, scale = 3)
    private BigDecimal lowStock = BigDecimal.ZERO;

    @Column(name = "total_stock", precision = 12, scale = 3)
    private BigDecimal totalStock = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "storage_location")
    private InventoryStorageLocation storageLocation;


    /* Supplier Information */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "preferred_supplier_id")
    private AppSupplier preferredSupplier;

    @Enumerated(EnumType.STRING)
    @Column(name = "purchase_unit")
    private InventoryUnit purchaseUnit;

    @Column(name = "unit_cost", precision = 12, scale = 2)
    private BigDecimal unitCost;

    @Column(name = "conversion_quantity", precision = 12, scale = 2)
    private BigDecimal conversionQuantity;


    /* Receiving Information */
    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    @Column(name = "invoice_no")
    private String invoiceNumber;

    @Column(name = "manufacturing_date")
    private LocalDate manufacturingDate;

    @Column(name = "expiration_date")
    private LocalDate expirationDate;

    /* Item Image */
    @Column(name = "item_link")
    private String itemLink;

    @Column(name = "item_filename")
    private String itemFilename;


    /* Item Status and indicator */
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private ItemStatus status;

    @Column(name = "track_stock")
    private Boolean trackStock = true;

    @Column(name = "track_expiration")
    private Boolean trackExpiration = false;

    @OneToMany(mappedBy = "inventoryItem", fetch = FetchType.LAZY)
    private List<AppInventoryBatch> inventoryBatches = new ArrayList<>();
}
