package ph.com.tteh.repository.product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ph.com.tteh.entity.product.AppInventoryWeeklyStock;
import ph.com.tteh.enums.product.ItemStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AppInventoryWeeklyStockRepository extends JpaRepository<AppInventoryWeeklyStock, Long> {

    List<AppInventoryWeeklyStock> findByInventoryItem_IdInAndWeekStartDate(List<Long> inventoryItemIds, LocalDate weekStartDate);
    Optional<AppInventoryWeeklyStock> findByInventoryItem_IdAndWeekStartDate(Long inventoryItemId, LocalDate weekStartDate);

    @Query("""
    SELECT ws
    FROM AppInventoryWeeklyStock ws
    JOIN ws.inventoryItem item
    WHERE item.branch.branchCode = :branchCode
      AND (
             ws.dateMonday = :today
          OR ws.dateTuesday = :today
          OR ws.dateWednesday = :today
          OR ws.dateThursday = :today
          OR ws.dateFriday = :today
          OR ws.dateSaturday = :today
          OR ws.dateSunday = :today
      )
    """)
    List<AppInventoryWeeklyStock> findAllByDateAndBranch(@Param("today") LocalDate today, @Param("branchCode") String branchCode);

    Optional<AppInventoryWeeklyStock> findByInventoryItem_Id(Long inventoryItemId);

    @Query("""
    SELECT CASE
        WHEN COUNT(i.id) = 0 THEN FALSE
        WHEN SUM(
            CASE
                WHEN
                    (:dayOfWeek = 2 AND s.finalizedMonday = TRUE) OR
                    (:dayOfWeek = 3 AND s.finalizedTuesday = TRUE) OR
                    (:dayOfWeek = 4 AND s.finalizedWednesday = TRUE) OR
                    (:dayOfWeek = 5 AND s.finalizedThursday = TRUE) OR
                    (:dayOfWeek = 6 AND s.finalizedFriday = TRUE) OR
                    (:dayOfWeek = 7 AND s.finalizedSaturday = TRUE) OR
                    (:dayOfWeek = 1 AND s.finalizedSunday = TRUE)
                THEN 1
                ELSE 0
            END
        ) = COUNT(i.id) THEN TRUE
        ELSE FALSE
    END
    FROM AppInventoryItem i
    LEFT JOIN i.weeklyStockRecords s
        ON s.weekStartDate = :weekStartDate
    WHERE i.branch.branchCode = :branchCode
      AND i.status = :status
    """)
    Boolean areAllItemsFinalized(
            @Param("branchCode") String branchCode,
            @Param("weekStartDate") LocalDate weekStartDate,
            @Param("dayOfWeek") int dayOfWeek,
            @Param("status") ItemStatus status
    );
}
