package ph.com.tteh.repository.product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ph.com.tteh.entity.product.AppSupplier;

@Repository
public interface AppSupplierRepository extends JpaRepository<AppSupplier, Long> {

    AppSupplier findBySupplierCode(String supplierCode);
}
