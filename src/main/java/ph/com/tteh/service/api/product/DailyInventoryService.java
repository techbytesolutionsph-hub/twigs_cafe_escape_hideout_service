package ph.com.tteh.service.api.product;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ph.com.tteh.dto.product.*;
import ph.com.tteh.dto.response.CommonResponse;
import ph.com.tteh.entity.product.AppInventoryItem;
import ph.com.tteh.entity.product.AppInventoryWeeklyStock;
import ph.com.tteh.entity.product.AppStockAdjustment;
import ph.com.tteh.entity.user.AppBranch;
import ph.com.tteh.enums.product.InventoryHandlingArea;
import ph.com.tteh.enums.product.InventoryStockStatus;
import ph.com.tteh.enums.product.ItemStatus;
import ph.com.tteh.enums.product.StockAdjustmentType;
import ph.com.tteh.exception.ServiceException;
import ph.com.tteh.repository.product.AppInventoryItemRepository;
import ph.com.tteh.repository.product.AppInventoryWeeklyStockRepository;
import ph.com.tteh.repository.product.AppStockAdjustmentRepository;
import ph.com.tteh.service.util.CommonStringUtils;
import ph.com.tteh.service.util.MethodBuilder;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@RequiredArgsConstructor
@Service
public class DailyInventoryService {

    private final AppInventoryWeeklyStockRepository appInventoryWeeklyStockRepository;
    private final AppInventoryItemRepository appInventoryItemRepository;
    private final AppStockAdjustmentRepository appStockAdjustmentRepository;
    private final InventoryItemService inventoryItemService;
    private final ProductInventoryService productInventoryService;

    @Transactional
    public CommonResponse saveOrUpdateDailyInventoryForm(String uuid, DailyStockRequest request) throws ServiceException {

        LocalDate inventoryDate = request.getInventoryDate();
        LocalDate weekStartDate = request.getWeekStartDate();
        LocalDate weekEndDate = request.getWeekEndDate();

        /* Validate Date Fields */
        this.validateDailyStockRequest(inventoryDate, weekStartDate, weekEndDate);

        boolean finalized = Boolean.TRUE.equals(request.getFinalized());

        for (DailyStockItemRequest itemRequest : request.getItems()) {

            AppInventoryItem inventoryItem = inventoryItemService.findInventoryItemById(uuid, itemRequest.getInventoryItemId());
            AppInventoryWeeklyStock weeklyStock = this.findByInventoryItemId(itemRequest.getInventoryItemId());

            weeklyStock.setWeekStartDate(weekStartDate);
            weeklyStock.setWeekEndDate(weekEndDate);
            weeklyStock.setInventoryItem(inventoryItem);
            weeklyStock.setInventoryUnit(itemRequest.getInventoryUnit());

            BigDecimal openingStock = this.getStockValue(itemRequest.getClosingStock());
            BigDecimal closingStock = this.getStockValue(itemRequest.getClosingStock());
            BigDecimal restockQuantity = this.getStockValue(itemRequest.getRestockQuantity());

            /* Update the submitted day. */
            MethodBuilder.updateDailyStock(weeklyStock, inventoryDate, openingStock, restockQuantity, closingStock, finalized);
            appInventoryWeeklyStockRepository.save(weeklyStock);

            /* Update the inventory item's current stock. */
            inventoryItem.setOpeningStock(itemRequest.getClosingStock());
            inventoryItem.setInventoryStockStatus(
                    this.determineStockStatus(itemRequest.getClosingStock(), itemRequest.getLowStock())
            );

            appInventoryItemRepository.save(inventoryItem);
        }

        return CommonResponse.builder()
                .returnCode(HttpStatus.OK.value())
                .returnMessage(finalized
                        ? "Daily inventory finalized successfully!"
                        : "Daily inventory draft saved successfully!")
                .build();
    }

    @Transactional(readOnly = true)
    public InventoryDailyStockResponse getInventoryDailyStock(String uuid, InventoryDailyStockRequest request) throws ServiceException {

        AppBranch branch = productInventoryService.getBranchByCode(uuid, request.getBranchCode());
        LocalDate inventoryDate = request.getInventoryDate();
        LocalDate weekStartDate = inventoryDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate weekEndDate = weekStartDate.plusDays(6);

        /* Retrieve active inventory items by branch and optional handling area. */
        Set<InventoryHandlingArea> handlingAreas = request.getHandlingAreas();
        List<AppInventoryItem> inventoryItems;

        if (handlingAreas != null && !handlingAreas.isEmpty()) {
            inventoryItems = appInventoryItemRepository.findItems(request.getBranchCode(), handlingAreas, ItemStatus.ACTIVE);
        } else {
            inventoryItems = appInventoryItemRepository.findItems(request.getBranchCode(), ItemStatus.ACTIVE);
        }

        InventoryDailyStockResponse response = new InventoryDailyStockResponse();

        response.setBranch(BranchResponse.builder()
                .branchId(branch.getBranchId())
                .branchCode(branch.getBranchCode())
                .branchName(branch.getBranchName())
                .address(branch.getAddress())
                .isActive(branch.isActive())
                .build());

        int dayOfWeek = inventoryDate.getDayOfWeek().getValue() % 7 + 1;

        Boolean isFinalized = appInventoryWeeklyStockRepository.areAllItemsFinalized(
                request.getBranchCode(),
                weekStartDate,
                dayOfWeek,
                ItemStatus.ACTIVE
        );

        response.setInventoryDate(inventoryDate);
        response.setWeekStartDate(weekStartDate);
        response.setWeekEndDate(weekEndDate);
        response.setHandlingAreas(handlingAreas);
        response.setIsFinalized(Boolean.TRUE.equals(isFinalized));

        if (inventoryItems.isEmpty()) {
            response.setItems(new ArrayList<>());
            return response;
        }

        List<InventoryDailyStockResponse.ItemInventoryResponse> items =
                inventoryItems.stream()
                        .map(item -> InventoryDailyStockResponse
                                .ItemInventoryResponse.builder()
                                .inventoryItemId(item.getId())
                                .itemName(item.getItemName())
                                .inventoryUnit(item.getInventoryUnit())
                                .maximumStock(item.getMaximumStock())
                                .lowStock(item.getLowStock())
                                .openingStock(defaultZero(item.getOpeningStock()))
                                .closingStock(BigDecimal.ZERO)
                                .finalized(isFinalized)
                                .remarks(null)
                                .build())
                        .toList();

        response.setItems(items);

        return response;
    }

    @Transactional
    public CommonResponse addStockAdjustment(String uuid, StockAdjustmentRequest request) throws ServiceException {

        AppBranch branch = productInventoryService.getBranchByCode(uuid, request.getBranchCode());
        AppInventoryItem item = inventoryItemService.findInventoryItemById(uuid, request.getId());

        /* Validate adjustment date. */
        if (request.getAdjustmentDate() == null) {
            throw new ServiceException("Adjustment date is required.");
        }

        /* Validate adjustment quantity. */
        if (request.getQuantity() == null
                || request.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ServiceException("Adjustment quantity must be greater than zero.");
        }

        /* Validate adjustment type. */
        if (request.getAdjustmentType() == null) {
            throw new ServiceException("Please select an adjustment type.");
        }

        LocalDate adjustmentDate = request.getAdjustmentDate();

        LocalDate weekStartDate = adjustmentDate.with(
                TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)
        );

        /* Retrieve or create the weekly stock record. */
        AppInventoryWeeklyStock weeklyStock = appInventoryWeeklyStockRepository
                .findByInventoryItem_IdAndWeekStartDate(item.getId(), weekStartDate)
                .orElseGet(() -> {
                    AppInventoryWeeklyStock newWeeklyStock = new AppInventoryWeeklyStock();
                    newWeeklyStock.setInventoryItem(item);
                    newWeeklyStock.setWeekStartDate(weekStartDate);
                    newWeeklyStock.setWeekEndDate(weekStartDate.plusDays(6));
                    newWeeklyStock.setInventoryUnit(item.getInventoryUnit());

                    return newWeeklyStock;
                });

        /* Retrieve the selected day's opening, added, and wastage values. */
        BigDecimal openingStock;
        BigDecimal addedStock;
        BigDecimal wastageStock;

        switch (adjustmentDate.getDayOfWeek()) {

            case MONDAY -> {
                openingStock = weeklyStock.getOpeningMonday();
                addedStock = weeklyStock.getAddedMonday();
                wastageStock = weeklyStock.getWastageMonday();
            }

            case TUESDAY -> {
                openingStock = weeklyStock.getOpeningTuesday();
                addedStock = weeklyStock.getAddedTuesday();
                wastageStock = weeklyStock.getWastageTuesday();
            }

            case WEDNESDAY -> {
                openingStock = weeklyStock.getOpeningWednesday();
                addedStock = weeklyStock.getAddedWednesday();
                wastageStock = weeklyStock.getWastageWednesday();
            }

            case THURSDAY -> {
                openingStock = weeklyStock.getOpeningThursday();
                addedStock = weeklyStock.getAddedThursday();
                wastageStock = weeklyStock.getWastageThursday();
            }

            case FRIDAY -> {
                openingStock = weeklyStock.getOpeningFriday();
                addedStock = weeklyStock.getAddedFriday();
                wastageStock = weeklyStock.getWastageFriday();
            }

            case SATURDAY -> {
                openingStock = weeklyStock.getOpeningSaturday();
                addedStock = weeklyStock.getAddedSaturday();
                wastageStock = weeklyStock.getWastageSaturday();
            }

            case SUNDAY -> {
                openingStock = weeklyStock.getOpeningSunday();
                addedStock = weeklyStock.getAddedSunday();
                wastageStock = weeklyStock.getWastageSunday();
            }

            default -> throw new IllegalStateException("Invalid adjustment date.");
        }

        /* Initialize the selected day's opening stock if not yet recorded. */
        openingStock = openingStock != null
                ? openingStock
                : defaultZero(item.getOpeningStock());

        addedStock = defaultZero(addedStock);
        wastageStock = defaultZero(wastageStock);

        /* Calculate the updated item inventory stock. */
        BigDecimal updatedItemStock = defaultZero(item.getOpeningStock());

        if (request.getAdjustmentType() == StockAdjustmentType.ADD_STOCK) {

            updatedItemStock = updatedItemStock.add(request.getQuantity());
            addedStock = addedStock.add(request.getQuantity());

        } else if (request.getAdjustmentType() == StockAdjustmentType.WASTAGE) {
            updatedItemStock = updatedItemStock.subtract(request.getQuantity());
            wastageStock = wastageStock.add(request.getQuantity());
        }

        /* Validate the resulting inventory item stock. */
        if (updatedItemStock.compareTo(BigDecimal.ZERO) < 0) {
            throw new ServiceException("Wastage quantity exceeds the available stock.");
        }

        /* Update only the selected day's opening, added, and wastage fields. */
        switch (adjustmentDate.getDayOfWeek()) {

            case MONDAY -> {
                weeklyStock.setOpeningMonday(openingStock);
                weeklyStock.setAddedMonday(addedStock);
                weeklyStock.setWastageMonday(wastageStock);
            }

            case TUESDAY -> {
                weeklyStock.setOpeningTuesday(openingStock);
                weeklyStock.setAddedTuesday(addedStock);
                weeklyStock.setWastageTuesday(wastageStock);
            }

            case WEDNESDAY -> {
                weeklyStock.setOpeningWednesday(openingStock);
                weeklyStock.setAddedWednesday(addedStock);
                weeklyStock.setWastageWednesday(wastageStock);
            }

            case THURSDAY -> {
                weeklyStock.setOpeningThursday(openingStock);
                weeklyStock.setAddedThursday(addedStock);
                weeklyStock.setWastageThursday(wastageStock);
            }

            case FRIDAY -> {
                weeklyStock.setOpeningFriday(openingStock);
                weeklyStock.setAddedFriday(addedStock);
                weeklyStock.setWastageFriday(wastageStock);
            }

            case SATURDAY -> {
                weeklyStock.setOpeningSaturday(openingStock);
                weeklyStock.setAddedSaturday(addedStock);
                weeklyStock.setWastageSaturday(wastageStock);
            }

            case SUNDAY -> {
                weeklyStock.setOpeningSunday(openingStock);
                weeklyStock.setAddedSunday(addedStock);
                weeklyStock.setWastageSunday(wastageStock);
            }
        }

        appInventoryWeeklyStockRepository.save(weeklyStock);

        /* Update AppInventoryItem opening stock independently. */
        item.setOpeningStock(updatedItemStock);
        item.setInventoryStockStatus(
                determineStockStatus(updatedItemStock, item.getLowStock())
        );

        appInventoryItemRepository.save(item);

        /* Build and save stock adjustment history. */
        AppStockAdjustment stockAdjustment = new AppStockAdjustment();
        stockAdjustment.setBranch(branch);
        stockAdjustment.setAdjustmentDate(adjustmentDate);
        stockAdjustment.setAdjustmentType(request.getAdjustmentType());
        stockAdjustment.setQuantity(request.getQuantity());
        stockAdjustment.setInventoryUnit(request.getInventoryUnit());
        stockAdjustment.setReason(request.getReason());
        stockAdjustment.setRemarks(request.getRemarks());
        stockAdjustment.setInventoryItem(item);

        appStockAdjustmentRepository.save(stockAdjustment);

        return CommonResponse.builder()
                .returnCode(HttpStatus.OK.value())
                .returnMessage(request.getAdjustmentType() == StockAdjustmentType.ADD_STOCK
                        ? "Stock added successfully!"
                        : "Wastage recorded successfully!")
                .build();
    }


    private InventoryStockStatus determineStockStatus(BigDecimal closingStock, BigDecimal lowStock) {

        if (closingStock == null || closingStock.compareTo(BigDecimal.ZERO) <= 0) {
            return InventoryStockStatus.OUT_OF_STOCK;
        }

        if (lowStock != null && closingStock.compareTo(lowStock) <= 0) {
            return InventoryStockStatus.LOW_STOCK;
        }

        return InventoryStockStatus.IN_STOCK;
    }

    private void validateDailyStockRequest(LocalDate inventoryDate, LocalDate weekStartDate, LocalDate weekEndDate) throws ServiceException {

        if (inventoryDate.isBefore(weekStartDate) || inventoryDate.isAfter(weekEndDate)) {
            throw new ServiceException(HttpStatus.BAD_REQUEST.value(), CommonStringUtils.ERR_INVENTORY_DATE_MUST_BE_WITHIN_SELECTED_WEEK);
        }

        if (weekStartDate.getDayOfWeek() != DayOfWeek.MONDAY || weekEndDate.getDayOfWeek() != DayOfWeek.SUNDAY) {
            throw new ServiceException(HttpStatus.BAD_REQUEST.value(), CommonStringUtils.ERR_INVENTORY_WEEK_MUST_START_ON_MONDAY_AND_END_ON_SUNDAY);
        }
    }

    private AppInventoryWeeklyStock findByInventoryItemId(Long inventoryItemId) {
        return appInventoryWeeklyStockRepository.findByInventoryItem_Id(inventoryItemId)
                .orElseGet(AppInventoryWeeklyStock::new);
    }

    private BigDecimal getStockValue(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    private BigDecimal defaultZero(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}
