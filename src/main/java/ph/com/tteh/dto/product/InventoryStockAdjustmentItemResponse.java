package ph.com.tteh.dto.product;

import lombok.*;
import ph.com.tteh.enums.product.InventoryHandlingArea;
import ph.com.tteh.enums.product.InventoryUnit;

import java.math.BigDecimal;

@Data
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryStockAdjustmentItemResponse {

    private Long inventoryItemId;
    private String itemName;
    private InventoryUnit inventoryUnit;
    private BigDecimal currentStock;
    private InventoryHandlingArea handlingArea;
}
