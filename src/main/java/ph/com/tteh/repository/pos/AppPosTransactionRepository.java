package ph.com.tteh.repository.pos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ph.com.tteh.entity.pos.AppPosTransaction;
import ph.com.tteh.enums.pos.TransactionStatus;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AppPosTransactionRepository extends JpaRepository<AppPosTransaction, Long>{

    List<AppPosTransaction> findByStatusOrderByTransactionDateDesc(TransactionStatus status);

    @Query("""
        SELECT t
        FROM AppPosTransaction t
        WHERE t.status = :status
          AND t.transactionDate >= :startDate
          AND t.transactionDate < :endDate
        ORDER BY t.transactionDate DESC
    """)
    List<AppPosTransaction> findTransactionsByDateRange(
            @Param("status") TransactionStatus status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
}
