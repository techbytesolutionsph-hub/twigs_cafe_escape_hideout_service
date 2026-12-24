package ph.com.tteh.service.util;

import org.springframework.stereotype.Component;
import ph.com.tteh.dto.product.InventoryDailyStockRequest;
import ph.com.tteh.entity.product.AppInventoryWeeklyStock;
import ph.com.tteh.enums.product.InventoryHandlingArea;

import java.math.BigDecimal;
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

    public static void updateDailyStock(AppInventoryWeeklyStock stock, LocalDate date, BigDecimal opening,
                                  BigDecimal restock, BigDecimal closing, boolean finalized) {

        switch (date.getDayOfWeek()) {

            case MONDAY -> {
                stock.setDateMonday(date);
                stock.setOpeningMonday(opening);
                stock.setRestockQuantityMonday(restock);
                stock.setClosingMonday(closing);
                stock.setFinalizedMonday(finalized);
                stock.setRemarksMonday(null);
            }

            case TUESDAY -> {
                stock.setDateTuesday(date);
                stock.setOpeningTuesday(opening);
                stock.setRestockQuantityTuesday(restock);
                stock.setClosingTuesday(closing);
                stock.setFinalizedTuesday(finalized);
                stock.setRemarksTuesday(null);
            }

            case WEDNESDAY -> {
                stock.setDateWednesday(date);
                stock.setOpeningWednesday(opening);
                stock.setRestockQuantityWednesday(restock);
                stock.setClosingWednesday(closing);
                stock.setFinalizedWednesday(finalized);
                stock.setRemarksWednesday(null);
            }

            case THURSDAY -> {
                stock.setDateThursday(date);
                stock.setOpeningThursday(opening);
                stock.setRestockQuantityThursday(restock);
                stock.setClosingThursday(closing);
                stock.setFinalizedThursday(finalized);
                stock.setRemarksThursday(null);
            }

            case FRIDAY -> {
                stock.setDateFriday(date);
                stock.setOpeningFriday(opening);
                stock.setRestockQuantityFriday(restock);
                stock.setClosingFriday(closing);
                stock.setFinalizedFriday(finalized);
                stock.setRemarksFriday(null);
            }

            case SATURDAY -> {
                stock.setDateSaturday(date);
                stock.setOpeningSaturday(opening);
                stock.setRestockQuantitySaturday(restock);
                stock.setClosingSaturday(closing);
                stock.setFinalizedSaturday(finalized);
                stock.setRemarksSaturday(null);
            }

            case SUNDAY -> {
                stock.setDateSunday(date);
                stock.setOpeningSunday(opening);
                stock.setRestockQuantitySunday(restock);
                stock.setClosingSunday(closing);
                stock.setFinalizedSunday(finalized);
                stock.setRemarksSunday(null);
            }
        }
    }
}
