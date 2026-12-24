package ph.com.tteh.repository.product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ph.com.tteh.entity.product.AppInventoryItem;
import ph.com.tteh.enums.product.InventoryHandlingArea;
import ph.com.tteh.enums.product.ItemStatus;

import java.util.List;
import java.util.Set;

@Repository
public interface AppInventoryItemRepository extends JpaRepository<AppInventoryItem, Long> {

    long countByCategory_Id(Long categoryId);
    Long countByCategory_CategoryCode(String categoryCode);

    List<AppInventoryItem> findAllByStatusOrderByIdDesc(ItemStatus status);

    AppInventoryItem findBySku(String sku);

    @Query("SELECT i.sku FROM AppInventoryItem i WHERE i.category.id = :categoryId AND i.sku IS NOT NULL")
    List<String> findSkusByCategoryId(@Param("categoryId") Long categoryId);

    List<AppInventoryItem> findByBranch_BranchCodeAndInventoryHandlingAreaAndStatusOrderByItemNameAsc(
            String branchCode,
            InventoryHandlingArea handlingArea,
            ItemStatus status
    );

    List<AppInventoryItem> findByBranch_BranchCodeAndInventoryHandlingAreaInAndStatusOrderByItemNameAsc(
            String branchCode,
            Set<InventoryHandlingArea> handlingAreas,
            ItemStatus status
    );

    @Query("""
        SELECT i FROM AppInventoryItem i
        WHERE i.branch.branchCode = :branchCode
          AND i.inventoryHandlingArea IN :handlingAreas
          AND i.status = :status
        ORDER BY i.itemName ASC
    """)
    List<AppInventoryItem> findItems(
            @Param("branchCode") String branchCode,
            @Param("handlingAreas") Set<InventoryHandlingArea> handlingAreas,
            @Param("status") ItemStatus status
    );

    List<AppInventoryItem> findByBranch_BranchCodeAndStatusOrderByItemNameAsc(
            String branchCode,
            ItemStatus status
    );

    @Query("""
        SELECT i FROM AppInventoryItem i
        WHERE i.branch.branchCode = :branchCode
          AND i.status = :status
        ORDER BY i.itemName ASC
    """)
    List<AppInventoryItem> findItems(
            @Param("branchCode") String branchCode,
            @Param("status") ItemStatus status
    );

    @Query("""
        SELECT i
        FROM AppInventoryItem i
        WHERE i.branch.branchCode = :branchCode
          AND i.status = :status
        ORDER BY i.id DESC
    """)
    List<AppInventoryItem> findAllByBranchAndStatusOrderByIdDesc(
            @Param("branchCode") String branchCode,
            @Param("status") ItemStatus status
    );

}
