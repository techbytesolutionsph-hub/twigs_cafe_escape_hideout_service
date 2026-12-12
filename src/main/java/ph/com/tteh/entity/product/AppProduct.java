package ph.com.tteh.entity.product;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ph.com.tteh.entity.common.AuditableEntity;
import ph.com.tteh.entity.user.AppBranch;
import ph.com.tteh.enums.product.ItemStatus;
import ph.com.tteh.enums.product.InventoryUnit;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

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
    private InventoryUnit productUnit;

    @Column(name = "selling_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal sellingPrice;

    @Column(name = "cost_price", precision = 12, scale = 2)
    private BigDecimal costPrice;

    @Column(name = "sku")
    private String sku;

    @Column(name = "barcode")
    private String barcode;

    @Column(name = "product_link")
    private String productLink;

    @Column(name = "product_filename")
    private String productFilename;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ItemStatus status;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AppProductVariant> variants = new ArrayList<>();

    public void updateVariants(List<AppProductVariant> updatedVariants) {
        this.variants.clear();

        if (updatedVariants != null) {
            updatedVariants.forEach(variant -> {
                variant.setProduct(this);
                this.variants.add(variant);
            });
        }
    }
}
