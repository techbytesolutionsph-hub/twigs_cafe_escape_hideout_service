package ph.com.tteh.dto.product;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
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

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ProductVariantResponse {
        private Long id;
        private String variantName;
        private BigDecimal sellingPrice;
        private ItemStatus status;
    }
}
