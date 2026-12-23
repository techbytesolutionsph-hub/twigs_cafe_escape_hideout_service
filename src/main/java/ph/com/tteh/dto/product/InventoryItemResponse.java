package ph.com.tteh.dto.product;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import ph.com.tteh.enums.product.InventoryStorageLocation;
import ph.com.tteh.enums.product.InventoryUnit;
import ph.com.tteh.enums.product.ItemStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class InventoryItemResponse {

    private Long id;
    private String itemName;
    private BranchResponse branch;
    private ProductCategoryResponse category;
    private String invoiceNumber;
    private String sku;
    private String barcode;
    private String description;

    private InventoryUnit inventoryUnit;
    private BigDecimal unitPrice;
    private BigDecimal maximumStock;
    private BigDecimal lowStock;
    private BigDecimal openingStock;
    private BigDecimal totalStock;
    private BigDecimal totalStockValue;
    private LocalDate expirationDate;
    private Boolean isPerishable;
    private Boolean trackStock;

    private AppSupplierResponse supplier;
    private InventoryUnit purchaseUnit;
    private BigDecimal purchaseQuantity;
    private BigDecimal purchaseUnitCost;
    private InventoryUnit conversionUnit;
    private BigDecimal conversionQuantity;
    private BigDecimal conversionUnitCost;

    private String itemLink;
    private String itemFilename;

    private ItemStatus status;

}
