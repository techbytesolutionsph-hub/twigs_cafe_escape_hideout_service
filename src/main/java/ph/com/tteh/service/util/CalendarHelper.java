package ph.com.tteh.service.util;

import org.springframework.stereotype.Component;
import ph.com.tteh.entity.product.AppInventoryWeeklyStock;
import ph.com.tteh.enums.product.DailyStockValues;

import java.math.BigDecimal;
import java.time.DayOfWeek;

@Component
public final class CalendarHelper {

    public void initializeMonday(AppInventoryWeeklyStock stock, BigDecimal opening) {
        stock.setOpeningMonday(opening);
        stock.setAddedMonday(BigDecimal.ZERO);
        stock.setWastageMonday(BigDecimal.ZERO);
        stock.setRestockQuantityMonday(BigDecimal.ZERO);
        stock.setClosingMonday(opening);
    }

    public void initializeTuesday(AppInventoryWeeklyStock stock, BigDecimal opening) {
        stock.setOpeningTuesday(opening);
        stock.setAddedTuesday(BigDecimal.ZERO);
        stock.setWastageTuesday(BigDecimal.ZERO);
        stock.setRestockQuantityTuesday(BigDecimal.ZERO);
        stock.setClosingTuesday(opening);
    }

    public void initializeWednesday(AppInventoryWeeklyStock stock, BigDecimal opening) {
        stock.setOpeningWednesday(opening);
        stock.setAddedWednesday(BigDecimal.ZERO);
        stock.setWastageWednesday(BigDecimal.ZERO);
        stock.setRestockQuantityWednesday(BigDecimal.ZERO);
        stock.setClosingWednesday(opening);
    }

    public void initializeThursday(AppInventoryWeeklyStock stock, BigDecimal opening) {
        stock.setOpeningThursday(opening);
        stock.setAddedThursday(BigDecimal.ZERO);
        stock.setWastageThursday(BigDecimal.ZERO);
        stock.setRestockQuantityThursday(BigDecimal.ZERO);
        stock.setClosingThursday(opening);
    }

    public void initializeFriday(AppInventoryWeeklyStock stock, BigDecimal opening) {
        stock.setOpeningFriday(opening);
        stock.setAddedFriday(BigDecimal.ZERO);
        stock.setWastageFriday(BigDecimal.ZERO);
        stock.setRestockQuantityFriday(BigDecimal.ZERO);
        stock.setClosingFriday(opening);
    }

    public void initializeSaturday(AppInventoryWeeklyStock stock, BigDecimal opening) {
        stock.setOpeningSaturday(opening);
        stock.setAddedSaturday(BigDecimal.ZERO);
        stock.setWastageSaturday(BigDecimal.ZERO);
        stock.setRestockQuantitySaturday(BigDecimal.ZERO);
        stock.setClosingSaturday(opening);
    }

    public void initializeSunday(AppInventoryWeeklyStock stock, BigDecimal opening) {
        stock.setOpeningSunday(opening);
        stock.setAddedSunday(BigDecimal.ZERO);
        stock.setWastageSunday(BigDecimal.ZERO);
        stock.setRestockQuantitySunday(BigDecimal.ZERO);
        stock.setClosingSunday(opening);
    }

    public DailyStockValues getDailyStockValues(AppInventoryWeeklyStock stock, DayOfWeek dayOfWeek) {

        return switch (dayOfWeek) {

            case MONDAY -> new DailyStockValues(
                    stock.getOpeningMonday(),
                    stock.getAddedMonday(),
                    stock.getWastageMonday(),
                    stock.getRestockQuantityMonday(),
                    stock.getClosingMonday(),
                    stock.getFinalizedMonday(),
                    stock.getRemarksMonday()
            );

            case TUESDAY -> new DailyStockValues(
                    stock.getOpeningTuesday(),
                    stock.getAddedTuesday(),
                    stock.getWastageTuesday(),
                    stock.getRestockQuantityTuesday(),
                    stock.getClosingTuesday(),
                    stock.getFinalizedTuesday(),
                    stock.getRemarksTuesday()
            );

            case WEDNESDAY -> new DailyStockValues(
                    stock.getOpeningWednesday(),
                    stock.getAddedWednesday(),
                    stock.getWastageWednesday(),
                    stock.getRestockQuantityWednesday(),
                    stock.getClosingWednesday(),
                    stock.getFinalizedWednesday(),
                    stock.getRemarksWednesday()
            );

            case THURSDAY -> new DailyStockValues(
                    stock.getOpeningThursday(),
                    stock.getAddedThursday(),
                    stock.getWastageThursday(),
                    stock.getRestockQuantityThursday(),
                    stock.getClosingThursday(),
                    stock.getFinalizedThursday(),
                    stock.getRemarksThursday()
            );

            case FRIDAY -> new DailyStockValues(
                    stock.getOpeningFriday(),
                    stock.getAddedFriday(),
                    stock.getWastageFriday(),
                    stock.getRestockQuantityFriday(),
                    stock.getClosingFriday(),
                    stock.getFinalizedFriday(),
                    stock.getRemarksFriday()
            );

            case SATURDAY -> new DailyStockValues(
                    stock.getOpeningSaturday(),
                    stock.getAddedSaturday(),
                    stock.getWastageSaturday(),
                    stock.getRestockQuantitySaturday(),
                    stock.getClosingSaturday(),
                    stock.getFinalizedSaturday(),
                    stock.getRemarksSaturday()
            );

            case SUNDAY -> new DailyStockValues(
                    stock.getOpeningSunday(),
                    stock.getAddedSunday(),
                    stock.getWastageSunday(),
                    stock.getRestockQuantitySunday(),
                    stock.getClosingSunday(),
                    stock.getFinalizedSunday(),
                    stock.getRemarksSunday()
            );
        };
    }

}
