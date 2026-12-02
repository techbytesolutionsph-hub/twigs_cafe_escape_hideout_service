package ph.com.tteh.repository.product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ph.com.tteh.entity.product.AppInventoryItem;

@Repository
public interface AppInventoryItemRepository extends JpaRepository<AppInventoryItem, Long> {

    long countByCategory_Id(Long categoryId);
}
