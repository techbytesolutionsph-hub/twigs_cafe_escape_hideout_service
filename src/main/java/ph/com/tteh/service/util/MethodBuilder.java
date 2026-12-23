package ph.com.tteh.service.util;

import org.springframework.stereotype.Component;
import ph.com.tteh.dto.product.InventoryDailyStockRequest;
import ph.com.tteh.enums.product.InventoryHandlingArea;

import java.time.LocalDate;
import java.util.Set;

@Component
public final class MethodBuilder {

    public static InventoryDailyStockRequest buildInventoryDailyStockRequest(String branch, Set<InventoryHandlingArea> handlingAreas){
        return InventoryDailyStockRequest.builder()
                .branchCode(branch)
                .inventoryDate(LocalDate.now())
                .handlingAreas(handlingAreas)
                .build();
    }
}
