package ph.com.tteh.dto.product;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import ph.com.tteh.enums.product.InventoryUnit;
import ph.com.tteh.enums.product.ItemStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {

    private Long id;
    private String productName;
    private BranchResponse branch;
    private ProductCategoryResponse category;
    private InventoryUnit productUnit;
    private BigDecimal sellingPrice;
    private BigDecimal costPrice;
    private String sku;
    private String barcode;
    private String productLink;
    private String productFilename;
    private ItemStatus status;

    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;

    private List<ProductVariantResponse> variants;

    @Data
    public static class ProductVariantResponse {
        private Long id;
        private String variantName;
        private BigDecimal sellingPrice;
        private ItemStatus status;
    }
}
