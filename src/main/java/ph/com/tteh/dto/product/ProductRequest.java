package ph.com.tteh.dto.product;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import ph.com.tteh.enums.product.InventoryUnit;
import ph.com.tteh.enums.product.ItemStatus;

import java.math.BigDecimal;
import java.util.List;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProductRequest {

    private String productName;
    private String branchCode;
    private String categoryCode;
    private InventoryUnit productUnit;
    private BigDecimal sellingPrice;
    private BigDecimal costPrice;
    private String sku;
    private String barcode;
    private String productLink;
    private String productFilename;

    private List<ProductVariantRequest> variants;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ProductVariantRequest {
        private Long id;
        private String variantName;
        private BigDecimal sellingPrice;
        private ItemStatus status;
    }
}
