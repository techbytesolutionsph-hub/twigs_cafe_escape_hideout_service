package ph.com.tteh.repository.settings;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ph.com.tteh.entity.user.AppBranch;

@Repository
public interface AppBranchRepository extends JpaRepository<AppBranch, Long> {

    boolean existsByBranchCode(String branchCode);
    AppBranch findByBranchCode(String branchCode);
}
