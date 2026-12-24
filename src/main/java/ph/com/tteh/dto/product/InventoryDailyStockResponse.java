
package ph.com.tteh.dto.product;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import ph.com.tteh.enums.product.InventoryHandlingArea;
import ph.com.tteh.enums.product.InventoryUnit;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryDailyStockResponse {

    private BranchResponse branch;
    private LocalDate inventoryDate;
    private LocalDate weekStartDate;
    private LocalDate weekEndDate;
    private Boolean isFinalized;
    private Set<InventoryHandlingArea> handlingAreas;

    private List<ItemInventoryResponse> items;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ItemInventoryResponse {

        private Long inventoryItemId;
        private String itemName;
        private InventoryUnit inventoryUnit;

        private BigDecimal maximumStock;
        private BigDecimal lowStock;
        private BigDecimal openingStock;
        private BigDecimal closingStock;

        private Boolean finalized;
        private String remarks;
    }
}