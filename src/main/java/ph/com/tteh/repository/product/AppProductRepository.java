package ph.com.tteh.repository.product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ph.com.tteh.entity.product.AppProduct;

import java.util.List;

@Repository
public interface AppProductRepository extends JpaRepository<AppProduct, Long> {

    long countByCategory_Id(Long categoryId);
    Long countByCategory_CategoryCode(String categoryCode);

    @Query("SELECT p.sku FROM AppProduct p WHERE p.category.id = :categoryId AND p.sku IS NOT NULL")
    List<String> findSkusByCategoryId(@Param("categoryId") Long categoryId);

    AppProduct findBySku(String sku);
}
