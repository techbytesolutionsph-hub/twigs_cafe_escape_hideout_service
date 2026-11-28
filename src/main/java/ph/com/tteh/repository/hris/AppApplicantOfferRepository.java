package ph.com.tteh.repository.hris;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ph.com.tteh.entity.hris.management.AppApplicantOffer;
import ph.com.tteh.enums.OfferStatus;

import java.util.Collection;

@Repository
public interface AppApplicantOfferRepository extends JpaRepository<AppApplicantOffer, Long> {

    AppApplicantOffer findByJobOrderNo(String jobOrderNo);
    long countByOfferStatus(OfferStatus offerStatus);
    long countByOfferStatusIn(Collection<OfferStatus> statuses);
}
