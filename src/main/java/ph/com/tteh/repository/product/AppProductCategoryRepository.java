package ph.com.tteh.repository.product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ph.com.tteh.entity.product.AppCategory;

@Repository
public interface AppProductCategoryRepository extends JpaRepository<AppCategory, Long> {

    AppCategory findByCategoryCode(String categoryCode);
    boolean existsByCategoryCode(String categoryCode);
}
