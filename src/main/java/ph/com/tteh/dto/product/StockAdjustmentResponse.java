package ph.com.tteh.dto.product;

import lombok.*;
import ph.com.tteh.enums.product.InventoryUnit;
import ph.com.tteh.enums.product.StockAdjustmentReason;
import ph.com.tteh.enums.product.StockAdjustmentType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockAdjustmentResponse {

    private Long id;
    private String itemName;
    private BranchResponse branch;
    private LocalDate adjustmentDate;
    private StockAdjustmentType adjustmentType;
    private BigDecimal quantity;
    private InventoryUnit inventoryUnit;
    private StockAdjustmentReason reason;
    private String remarks;

    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
}
