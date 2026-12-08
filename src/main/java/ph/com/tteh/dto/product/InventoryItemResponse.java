package ph.com.tteh.dto.product;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import ph.com.tteh.enums.product.InventoryStorageLocation;
import ph.com.tteh.enums.product.InventoryUnit;
import ph.com.tteh.enums.product.ItemSource;
import ph.com.tteh.enums.product.ItemStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class InventoryItemResponse {

    private Long id;
    private String itemName;
    private BranchResponse branch;
    private ProductCategoryResponse category;
    private ItemSource itemSource;
    private String sku;
    private String barcode;
    private String description;

    private InventoryUnit inventoryUnit;
    private BigDecimal openingStock;
    private BigDecimal lowStock;
    InventoryStorageLocation storageLocation;

    private AppSupplierResponse supplier;
    private InventoryUnit purchaseUnit;
    private BigDecimal unitCost;
    private BigDecimal conversionQuantity;

    private LocalDate deliveryDate;
    private String invoiceNumber;
    private LocalDate manufacturingDate;
    private LocalDate expirationDate;

    private String itemLink;
    private String itemFilename;

    private ItemStatus status;

    private List<AppInventoryBatchResponse> inventoryBatches;

}
