package ph.com.tteh.repository.product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ph.com.tteh.entity.product.AppInventoryWeeklyStock;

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
}
