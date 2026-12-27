package ph.com.tteh.repository.product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ph.com.tteh.entity.product.AppCategory;
import ph.com.tteh.entity.product.AppProduct;
import ph.com.tteh.enums.product.ItemStatus;

import java.util.List;

@Repository
public interface AppProductRepository extends JpaRepository<AppProduct, Long> {

    long countByCategory_Id(Long categoryId);
    Long countByCategory_CategoryCode(String categoryCode);

    @Query("SELECT p.sku FROM AppProduct p WHERE p.category.id = :categoryId AND p.sku IS NOT NULL")
    List<String> findSkusByCategoryId(@Param("categoryId") Long categoryId);

    @Query("SELECT COUNT(p) FROM AppProduct p")
    long countAllProducts();

    long countByStatus(ItemStatus status);

    @Query("SELECT COUNT(DISTINCT p.category.categoryCode) FROM AppProduct p")
    long countUniqueCategoryCodes();

    AppProduct findBySku(String sku);

    boolean existsBySku(String sku);

    @Query("SELECT p FROM AppProduct p WHERE p.branch.branchCode = :branchCode AND p.status = :status ORDER BY p.productName ASC")
    List<AppProduct> findProductsByBranchAndStatus(@Param("branchCode") String branchCode, @Param("status") ItemStatus status);

    @Query("""
        SELECT DISTINCT p.category
        FROM AppProduct p
        WHERE p.branch.branchCode = :branchCode
          AND p.status = 'ACTIVE'
          AND p.category IS NOT NULL
        ORDER BY p.category.categoryName ASC
    """)
    List<AppCategory> findActiveCategoriesWithProducts(@Param("branchCode") String branchCode);
}
