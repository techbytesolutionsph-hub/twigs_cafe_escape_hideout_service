package ph.com.tteh.repository.product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ph.com.tteh.entity.product.AppStockAdjustment;

@Repository
public interface AppStockAdjustmentRepository extends JpaRepository<AppStockAdjustment, Long> {
}
