package ph.com.tteh.repository.pos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ph.com.tteh.entity.pos.AppPosDeviceDetails;

@Repository
public interface AppPosDeviceDetailsRepository extends JpaRepository<AppPosDeviceDetails, Long> {
}
