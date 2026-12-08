package ph.com.tteh.repository.product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ph.com.tteh.entity.product.AppInventoryItem;

import java.util.List;

@Repository
public interface AppInventoryItemRepository extends JpaRepository<AppInventoryItem, Long> {

    long countByCategory_Id(Long categoryId);
    Long countByCategory_CategoryCode(String categoryCode);

    @Query("SELECT i.sku FROM AppInventoryItem i WHERE i.category.id = :categoryId AND i.sku IS NOT NULL")
    List<String> findSkusByCategoryId(@Param("categoryId") Long categoryId);
}
