package ph.com.tteh.repository.pos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ph.com.tteh.entity.pos.AppPosOrder;
import ph.com.tteh.enums.pos.OrderStatus;

import java.util.List;
import java.util.Optional;

@Repository
public interface AppPosOrderRepository extends JpaRepository<AppPosOrder, Long> {

    List<AppPosOrder> findByBranch_BranchCodeOrderByCreatedAtDesc(String branchCode);

    List<AppPosOrder> findByBranch_BranchCodeAndStatusOrderByCreatedAtDesc(
            String branchCode,
            OrderStatus status
    );


    Optional<AppPosOrder> findByIdAndBranch_BranchCode(
            Long id,
            String branchCode
    );

}
