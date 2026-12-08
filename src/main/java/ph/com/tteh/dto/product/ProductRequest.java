package ph.com.tteh.dto.product;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import ph.com.tteh.enums.product.InventoryUnit;

import java.math.BigDecimal;
import java.util.List;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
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

    @Data
    public static class ProductVariantRequest {
        private String variantName;
        private BigDecimal sellingPrice;
    }
}
