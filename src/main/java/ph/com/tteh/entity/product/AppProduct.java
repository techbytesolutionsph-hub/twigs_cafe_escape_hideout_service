package ph.com.tteh.entity.product;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ph.com.tteh.entity.common.AuditableEntity;
import ph.com.tteh.entity.user.AppBranch;
import ph.com.tteh.enums.product.ItemStatus;
import ph.com.tteh.enums.product.ProductUnit;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "tteh_app_pos_product")
@NoArgsConstructor
@AllArgsConstructor
public class AppProduct extends AuditableEntity {

    @Column(name = "product_name")
    private String productName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id")
    private AppBranch branch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private AppCategory category;

    @Enumerated(EnumType.STRING)
    @Column(name = "product_unit", nullable = false)
    private ProductUnit productUnit;

    @Column(name = "selling_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal sellingPrice;

    @Column(name = "cost_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal costPrice;

    @Column(name = "sku")
    private String sku;

    @Column(name = "barcode")
    private String barcode;

    @Column(name = "opening_stock", precision = 12, scale = 3)
    private BigDecimal openingStock = BigDecimal.ZERO;

    @Column(name = "low_stock", precision = 12, scale = 3)
    private BigDecimal lowStock = BigDecimal.ZERO;

    @Column(name = "quantity_on_hand", precision = 12, scale = 3)
    private BigDecimal quantityOnHand = BigDecimal.ZERO;

    @Column(name = "maximum_stock_level", precision = 12, scale = 3)
    private BigDecimal maximumStockLevel;

    @Column(name = "average_unit_cost", precision = 12, scale = 2)
    private BigDecimal averageUnitCost = BigDecimal.ZERO;

    @Column(name = "product_link")
    private String productLink;

    @Column(name = "product_filename")
    private String productFilename;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ItemStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "preferred_supplier_id")
    private AppSupplier preferredSupplier;

}
