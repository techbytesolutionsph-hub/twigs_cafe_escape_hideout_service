package ph.com.tteh.dto.product;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import ph.com.tteh.enums.product.InventoryUnit;

import java.math.BigDecimal;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class DailyStockItemRequest {

    private Long inventoryItemId;
    private InventoryUnit inventoryUnit;

    private BigDecimal openingStock;
    private BigDecimal maximumStock;
    private BigDecimal lowStock;
    private BigDecimal restockQuantity;
    private BigDecimal closingStock;

    private Boolean finalized;
}
