package ph.com.tteh.dto.product;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import ph.com.tteh.enums.product.InventoryUnit;
import ph.com.tteh.enums.product.StockAdjustmentReason;
import ph.com.tteh.enums.product.StockAdjustmentType;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class StockAdjustmentRequest {

    private Long id;
    private LocalDate adjustmentDate;
    private StockAdjustmentType adjustmentType;
    private String branchCode;
    private InventoryUnit inventoryUnit;
    private BigDecimal quantity;
    private StockAdjustmentReason reason;
    private String remarks;
}
