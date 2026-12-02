package ph.com.tteh.dto.product;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import ph.com.tteh.entity.user.AppBranch;
import ph.com.tteh.enums.product.ProductUnit;

import java.math.BigDecimal;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequest {

    private String productName;
    private AppBranch branch;
    private Long category;
    private ProductUnit productUnit;
    private BigDecimal sellingPrice;
    private BigDecimal costPrice;
    private String sku;
    private String barcode;
    private BigDecimal openingStock;
    private BigDecimal lowStock;
    private String productLink;
    private String productFilename;
    private Long preferredSupplier;
}
