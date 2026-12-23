package ph.com.tteh.dto.product;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import ph.com.tteh.enums.product.InventoryHandlingArea;
import ph.com.tteh.enums.product.InventoryStorageLocation;
import ph.com.tteh.enums.product.InventoryUnit;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class InventoryItemRequest {

    private Long id;
    private String itemName;
    private String branchCode;
    private String categoryCode;
    private String invoiceNumber;
    private InventoryStorageLocation storageLocation;
    private InventoryHandlingArea inventoryHandlingArea;
    private String sku;
    private String barcode;
    private String description;

    private InventoryUnit inventoryUnit;
    private BigDecimal unitPrice;
    private BigDecimal maximumStock;
    private BigDecimal lowStock;
    private BigDecimal openingStock;
    private LocalDate expirationDate;
    private Boolean isPerishable;
    private Boolean trackStock;

    private Boolean inventoryEnabled;
    private String supplierCode;
    private InventoryUnit purchaseUnit;
    private BigDecimal purchaseQuantity;
    private BigDecimal purchaseUnitCost;
    private InventoryUnit conversionUnit;
    private BigDecimal conversionQuantity;
    private BigDecimal conversionUnitCost;

    private String itemLink;
    private String itemFilename;
}
