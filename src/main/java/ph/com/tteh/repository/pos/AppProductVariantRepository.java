package ph.com.tteh.repository.pos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ph.com.tteh.entity.product.AppProductVariant;

import java.util.Optional;

@Repository
public interface AppProductVariantRepository extends JpaRepository<AppProductVariant, Long> {

    Optional<AppProductVariant> findByProduct_IdAndVariantNameIgnoreCase(
            Long productId,
            String variantName
    );

}

