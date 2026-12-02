package ph.com.tteh.repository.product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ph.com.tteh.entity.product.AppProduct;

@Repository
public interface AppProductRepository extends JpaRepository<AppProduct, Long> {

    long countByCategory_Id(Long categoryId);
}
