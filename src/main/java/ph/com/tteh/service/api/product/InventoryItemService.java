package ph.com.tteh.service.api.product;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ph.com.tteh.dto.product.*;
import ph.com.tteh.dto.response.CommonResponse;
import ph.com.tteh.entity.product.*;
import ph.com.tteh.entity.user.AppBranch;
import ph.com.tteh.enums.product.InventoryUnit;
import ph.com.tteh.enums.product.ItemStatus;
import ph.com.tteh.exception.ServiceException;
import ph.com.tteh.repository.product.*;
import ph.com.tteh.service.util.CalendarHelper;
import ph.com.tteh.service.util.logging.LoggingService;
import ph.com.tteh.service.util.product.ProductCodeGenerator;
import ph.com.tteh.utils.LocalDateUtils;
import ph.com.tteh.utils.ObjectUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@Service
public class InventoryItemService {

    private final AppProductRepository appProductRepository;
    private final AppInventoryItemRepository appInventoryItemRepository;
    private final AppInventoryWeeklyStockRepository appInventoryWeeklyStockRepository;
    private final AppSupplierRepository appSupplierRepository;
    private final AppStockAdjustmentRepository appStockAdjustmentRepository;
    private final ProductInventoryService productInventoryService;
    private final CalendarHelper calendarHelper;
    private final LoggingService loggingService;

    @Transactional
    public CommonResponse createInventoryItem(String uuid, InventoryItemRequest request) throws ServiceException {

        AppBranch branch = productInventoryService.getBranchByCode(uuid, request.getBranchCode());
        AppCategory category = productInventoryService.getCategoryByCode(uuid, request.getCategoryCode());

        AppSupplier supplier = Boolean.TRUE.equals(request.getInventoryEnabled())
                ? productInventoryService.getSupplierBySupplierCode(uuid, request.getSupplierCode())
                : null;

        AppInventoryItem item = new AppInventoryItem();
        item.setItemName(request.getItemName());
        item.setBranch(branch);
        item.setCategory(category);
        item.setInvoiceNumber(request.getInvoiceNumber());
        item.setStorageLocation(request.getStorageLocation());
        item.setInventoryHandlingArea(request.getInventoryHandlingArea());
        item.setDescription(request.getDescription());

        /* Item Configuration */
        item.setInventoryUnit(request.getInventoryUnit());
        item.setUnitPrice(request.getUnitPrice());
        item.setOpeningStock(request.getOpeningStock());
        item.setMaximumStock(request.getMaximumStock());
        item.setLowStock(request.getLowStock());
        item.setExpirationDate(request.getExpirationDate());
        item.setIsPerishable(Boolean.TRUE.equals(request.getIsPerishable()));
        item.setTrackStock(Boolean.TRUE.equals(request.getTrackStock()));

        /* Preferred Supplier Section */
        if (Boolean.TRUE.equals(request.getInventoryEnabled())) {
            item.setPreferredSupplier(supplier);
            item.setPurchaseUnit(request.getPurchaseUnit());
            item.setPurchaseQuantity(request.getPurchaseQuantity());
            item.setPurchaseUnitCost(request.getPurchaseUnitCost());
            item.setConversionUnit(request.getConversionUnit());
            item.setConversionQuantity(request.getConversionQuantity());
            item.setConversionUnitCost(request.getConversionUnitCost());

            item.setTotalStock(request.getPurchaseQuantity().multiply(request.getConversionQuantity()));
        } else {
            item.setPreferredSupplier(null);
            item.setPurchaseUnit(null);
            item.setPurchaseQuantity(null);
            item.setPurchaseUnitCost(null);
            item.setConversionUnit(null);
            item.setConversionQuantity(null);
            item.setConversionUnitCost(null);
        }

        item.setTrackExpiration(request.getExpirationDate() != null);

        item.setItemLink(request.getItemLink());
        item.setItemFilename(request.getItemFilename());

        item.setTrackStock(Boolean.TRUE);
        item.setInventoryStockStatus(productInventoryService.determineStockStatus(request.getOpeningStock(), request.getLowStock()));
        item.setStatus(ItemStatus.ACTIVE);
        item = appInventoryItemRepository.save(item);

        /* Initialize weekly inventory stock */
        AppInventoryWeeklyStock weeklyStock = getAppInventoryWeeklyStock(request, item);

        /* Save weekly stock */
        appInventoryWeeklyStockRepository.save(weeklyStock);

        item.setSku(ProductCodeGenerator.generateSku(
                request.getCategoryCode(),
                item.getItemName(),
                item.getId()
        ));
        item.setBarcode(request.getBarcode());

        appInventoryItemRepository.save(item);

        return CommonResponse.builder()
                .returnCode(HttpStatus.CREATED.value())
                .returnMessage("Inventory item created successfully!")
                .build();
    }

    public AppInventoryItem findInventoryItemById(String uuid, Long id) throws ServiceException {

        if (id == null) {
            throw new ServiceException(HttpStatus.BAD_REQUEST.value(), "Inventory item ID is required.");
        }

        return appInventoryItemRepository.findById(id)
                .orElseThrow(() -> {
                    loggingService.error(uuid, getClass().getName(), "Inventory item not found: " + id, HttpStatus.NOT_FOUND.value());
                    return new ServiceException(HttpStatus.NOT_FOUND.value(), "Inventory item not found: " + id);
                });
    }

    @Transactional
    public CommonResponse updateInventoryItem(String uuid, InventoryItemRequest request) throws ServiceException {

        AppInventoryItem item = this.findInventoryItemBySku(uuid, request.getSku());

        boolean isInventoryEnabled = Boolean.TRUE.equals(request.getInventoryEnabled());
        boolean isPerishable = Boolean.TRUE.equals(request.getIsPerishable());
        boolean trackStock = Boolean.TRUE.equals(request.getTrackStock());

        /* Inventory Settings */
        item.setInventoryUnit(request.getInventoryUnit());
        item.setUnitPrice(request.getUnitPrice());
        item.setMaximumStock(request.getMaximumStock());
        item.setLowStock(request.getLowStock());
        item.setOpeningStock(request.getOpeningStock());
        item.setExpirationDate(request.getExpirationDate());
        item.setIsPerishable(isPerishable);
        item.setTrackStock(trackStock);

        /* Supplier Information and Receiving Information */
        if (isInventoryEnabled) {

            /* Validate purchase and conversion quantities */
            if (request.getPurchaseQuantity() == null
                    || request.getPurchaseQuantity().compareTo(BigDecimal.ZERO) <= 0
                    || request.getConversionQuantity() == null
                    || request.getConversionQuantity().compareTo(BigDecimal.ZERO) <= 0) {

                throw new ServiceException("Invalid purchase or conversion quantity.");
            }

            AppSupplier supplier = request.getSupplierCode() != null
                    && !request.getSupplierCode().isBlank()
                    ? this.getSupplierBySupplierCode(uuid, request.getSupplierCode())
                    : null;

            item.setPreferredSupplier(supplier);
            item.setPurchaseUnit(request.getPurchaseUnit());
            item.setPurchaseQuantity(request.getPurchaseQuantity());
            item.setPurchaseUnitCost(request.getPurchaseUnitCost());
            item.setConversionUnit(request.getConversionUnit());
            item.setConversionQuantity(request.getConversionQuantity());
            item.setConversionUnitCost(request.getConversionUnitCost());

            item.setTotalStock(request.getPurchaseQuantity().multiply(request.getConversionQuantity()));
        }

        item.setTrackExpiration(request.getExpirationDate() != null);
        item.setInventoryStockStatus(productInventoryService.determineStockStatus(request.getOpeningStock(), request.getLowStock()));

        /* Save Inventory Item */
        appInventoryItemRepository.save(item);

        return CommonResponse.builder()
                .returnCode(HttpStatus.OK.value())
                .returnMessage("Inventory item updated successfully!")
                .build();
    }

    public AppSupplier getSupplierBySupplierCode(String uuid, String supplierCode) throws ServiceException {
        AppSupplier supplier = appSupplierRepository.findBySupplierCode(supplierCode);
        if (supplierCode == null) {
            loggingService.error(uuid, getClass().getName(), "Item supplier not found with supplier code: " +
                    supplierCode, HttpStatus.NOT_FOUND.value());
            throw new ServiceException(HttpStatus.NOT_FOUND.value(), "Item supplier not found.");
        }
        return supplier;
    }

    public AppInventoryItem findInventoryItemBySku(String uuid, String sku) throws ServiceException {
        AppInventoryItem appInventoryItem = appInventoryItemRepository.findBySku(sku);

        if (appInventoryItem == null) {
            loggingService.error(uuid, getClass().getName(), "Inventory item not found with product SKU: " +
                    sku, HttpStatus.NOT_FOUND.value());
            throw new ServiceException(HttpStatus.NOT_FOUND.value(), "Inventory item not found.");
        }
        return appInventoryItem;
    }

    public List<InventoryItemResponse> getAllInventoryItems() {
        List<AppInventoryItem> items = appInventoryItemRepository.findAll(
                Sort.by(Sort.Direction.DESC, "id")
        );

        List<InventoryItemResponse> responses = new ArrayList<>();

        for (AppInventoryItem item : items) {
            InventoryItemResponse response = ObjectUtils.copyAs(item,InventoryItemResponse.class);

            /* Branch */
            if (item.getBranch() != null) {
                AppBranch branch = item.getBranch();

                response.setBranch(BranchResponse.builder()
                        .branchId(branch.getBranchId())
                        .branchCode(branch.getBranchCode())
                        .branchName(branch.getBranchName())
                        .address(branch.getAddress())
                        .isActive(branch.isActive())
                        .build());
            }

            /* Category */
            if (item.getCategory() != null) {
                AppCategory category = item.getCategory();

                response.setCategory(ProductCategoryResponse.builder()
                        .id(category.getId())
                        .categoryCode(category.getCategoryCode())
                        .categoryName(category.getCategoryName())
                        .description(category.getDescription())
                        .linkedItemsCount(appInventoryItemRepository.countByCategory_CategoryCode(category.getCategoryCode()))
                        .active(category.getActive())
                        .build());
            }

            /* Preferred Supplier */
            if (item.getPreferredSupplier() != null) {
                AppSupplier supplier = item.getPreferredSupplier();

                response.setSupplier(AppSupplierResponse.builder()
                        .id(supplier.getId())
                        .supplierCode(supplier.getSupplierCode())
                        .supplierName(supplier.getSupplierName())
                        .contactPerson(supplier.getContactPerson())
                        .email(supplier.getEmail())
                        .phoneNumber(supplier.getPhoneNumber())
                        .address(supplier.getAddress())
                        .tin(supplier.getTin())
                        .paymentTerms(supplier.getPaymentTerms())
                        .notes(supplier.getNotes())
                        .active(supplier.getActive())
                        .createdAt(supplier.getCreatedAt())
                        .createdBy(supplier.getCreatedBy())
                        .updatedAt(supplier.getUpdatedAt())
                        .updatedBy(supplier.getUpdatedBy())
                        .build());
            }

            responses.add(response);
        }

        return responses;
    }

    public List<InventoryItemResponse> getAllActiveInventoryItems() {
        List<AppInventoryItem> items = appInventoryItemRepository.findAllByStatusOrderByIdDesc(ItemStatus.ACTIVE);

        List<InventoryItemResponse> responses = new ArrayList<>();

        for (AppInventoryItem item : items) {
            InventoryItemResponse response = ObjectUtils.copyAs(item,InventoryItemResponse.class);

            /* Branch */
            if (item.getBranch() != null) {
                AppBranch branch = item.getBranch();

                response.setBranch(BranchResponse.builder()
                        .branchId(branch.getBranchId())
                        .branchCode(branch.getBranchCode())
                        .branchName(branch.getBranchName())
                        .address(branch.getAddress())
                        .isActive(branch.isActive())
                        .build());
            }

            /* Category */
            if (item.getCategory() != null) {
                AppCategory category = item.getCategory();

                response.setCategory(ProductCategoryResponse.builder()
                        .id(category.getId())
                        .categoryCode(category.getCategoryCode())
                        .categoryName(category.getCategoryName())
                        .description(category.getDescription())
                        .linkedItemsCount(appInventoryItemRepository.countByCategory_CategoryCode(category.getCategoryCode()))
                        .active(category.getActive())
                        .build());
            }

            /* Preferred Supplier */
            if (item.getPreferredSupplier() != null) {
                AppSupplier supplier = item.getPreferredSupplier();

                response.setSupplier(AppSupplierResponse.builder()
                        .id(supplier.getId())
                        .supplierCode(supplier.getSupplierCode())
                        .supplierName(supplier.getSupplierName())
                        .contactPerson(supplier.getContactPerson())
                        .email(supplier.getEmail())
                        .phoneNumber(supplier.getPhoneNumber())
                        .address(supplier.getAddress())
                        .tin(supplier.getTin())
                        .paymentTerms(supplier.getPaymentTerms())
                        .notes(supplier.getNotes())
                        .active(supplier.getActive())
                        .createdAt(supplier.getCreatedAt())
                        .createdBy(supplier.getCreatedBy())
                        .updatedAt(supplier.getUpdatedAt())
                        .updatedBy(supplier.getUpdatedBy())
                        .build());
            }

            responses.add(response);
        }

        return responses;
    }

    public InventoryItemResponse getInventoryItemResponseBySku(String uuid, String sku) throws ServiceException {
        AppInventoryItem item = this.findInventoryItemBySku(uuid, sku);
        InventoryItemResponse response = ObjectUtils.copyAs(item, InventoryItemResponse.class);
        response.setTotalStock(item.getPurchaseQuantity());
        response.setTotalStockValue(productInventoryService.calculateTotalStockValue(item));

        if (item.getBranch() != null) {
            AppBranch branch = item.getBranch();

            response.setBranch(BranchResponse.builder()
                    .branchId(branch.getBranchId())
                    .branchCode(branch.getBranchCode())
                    .branchName(branch.getBranchName())
                    .address(branch.getAddress())
                    .isActive(branch.isActive())
                    .build());
        }

        /* Category */
        if (item.getCategory() != null) {
            AppCategory category = item.getCategory();

            response.setCategory(ProductCategoryResponse.builder()
                    .id(category.getId())
                    .categoryCode(category.getCategoryCode())
                    .categoryName(category.getCategoryName())
                    .description(category.getDescription())
                    .linkedItemsCount(appProductRepository.countByCategory_CategoryCode(category.getCategoryCode()))
                    .active(category.getActive())
                    .build());
        }


        /* Preferred Supplier */
        if (item.getPreferredSupplier() != null) {
            AppSupplier supplier = item.getPreferredSupplier();

            response.setSupplier(AppSupplierResponse.builder()
                    .id(supplier.getId())
                    .supplierCode(supplier.getSupplierCode())
                    .supplierName(supplier.getSupplierName())
                    .contactPerson(supplier.getContactPerson())
                    .email(supplier.getEmail())
                    .phoneNumber(supplier.getPhoneNumber())
                    .address(supplier.getAddress())
                    .tin(supplier.getTin())
                    .paymentTerms(supplier.getPaymentTerms())
                    .notes(supplier.getNotes())
                    .active(supplier.getActive())
                    .createdAt(supplier.getCreatedAt())
                    .createdBy(supplier.getCreatedBy())
                    .updatedAt(supplier.getUpdatedAt())
                    .updatedBy(supplier.getUpdatedBy())
                    .build());
        }

        return response;
    }

    @Transactional(readOnly = true)
    public List<InventoryStockAdjustmentItemResponse> getInventoryItemsForAdjustment(String branchCode) {

        List<AppInventoryItem> items = appInventoryItemRepository.findAllByBranchAndStatusOrderByIdDesc(branchCode, ItemStatus.ACTIVE);
        loggingService.info("", this.getClass().getName(), "", "Items : " + items);
        return items.stream()
                .map(item -> InventoryStockAdjustmentItemResponse.builder()
                        .inventoryItemId(item.getId())
                        .itemName(item.getItemName())
                        .inventoryUnit(item.getInventoryUnit())
                        .currentStock(item.getOpeningStock())
                        .handlingArea(item.getInventoryHandlingArea())
                        .build())
                .toList();
    }

    public CommonResponse deactivateItem(String uuid, String sku) throws ServiceException {

        AppInventoryItem item = this.findInventoryItemBySku(uuid, sku);
        item.setStatus(ItemStatus.INACTIVE);
        appInventoryItemRepository.save(item);

        AppProduct appProduct = appProductRepository.findBySku(sku);
        if (appProduct != null) {
            appProduct.setStatus(ItemStatus.INACTIVE);
            appProductRepository.save(appProduct);
        }

        return CommonResponse.builder()
                .returnCode(HttpStatus.OK.value())
                .returnMessage("Inventory item SKU " + sku + " has been disabled.")
                .build();
    }

    public CommonResponse activateItem(String uuid, String sku) throws ServiceException {

        AppInventoryItem item = this.findInventoryItemBySku(uuid, sku);
        item.setStatus(ItemStatus.ACTIVE);
        appInventoryItemRepository.save(item);

        AppProduct appProduct = appProductRepository.findBySku(sku);
        if (appProduct != null) {
            appProduct.setStatus(ItemStatus.ACTIVE);
            appProductRepository.save(appProduct);
        }

        return CommonResponse.builder()
                .returnCode(HttpStatus.OK.value())
                .returnMessage("Inventory item SKU " + sku + " has been enabled.")
                .build();
    }

    public List<StockAdjustmentResponse> getAllStockAdjustments(){
        List<AppStockAdjustment> stockAdjustments = appStockAdjustmentRepository.findAll(
                Sort.by(Sort.Direction.DESC, "id")
        );

        List<StockAdjustmentResponse> responses = new ArrayList<>();
        stockAdjustments.forEach(stockAdjustment -> {
            StockAdjustmentResponse response = ObjectUtils.copyAs(stockAdjustment, StockAdjustmentResponse.class);
            response.setItemName(stockAdjustment.getInventoryItem().getItemName());

            /* Branch */
            if (stockAdjustment.getBranch() != null) {
                AppBranch branch = stockAdjustment.getBranch();

                response.setBranch(BranchResponse.builder()
                        .branchId(branch.getBranchId())
                        .branchCode(branch.getBranchCode())
                        .branchName(branch.getBranchName())
                        .address(branch.getAddress())
                        .isActive(branch.isActive())
                        .build());
            }

            responses.add(response);
        });

        return responses;
    }

    @Transactional
    public void deductInventoryStock(String uuid, AppInventoryItem item, BigDecimal quantity, InventoryUnit soldUnit) throws ServiceException {

        BigDecimal deduction;

        // Same inventory unit
        if (item.getInventoryUnit() == soldUnit) {
            deduction = quantity;
        } else if (item.getConversionUnit() == soldUnit) {
            // Sold using conversion unit
            BigDecimal purchaseQuantity = item.getPurchaseQuantity();
            BigDecimal conversionQuantity = item.getConversionQuantity();

            if (purchaseQuantity == null || conversionQuantity == null || conversionQuantity.compareTo(BigDecimal.ZERO) <= 0) {
                throw new ServiceException(HttpStatus.BAD_REQUEST.value(), "Invalid inventory conversion.");
            }

            deduction = quantity;
        } else {
            throw new ServiceException(
                    HttpStatus.BAD_REQUEST.value(),
                    "Unsupported inventory unit."
            );
        }

        BigDecimal remainingStock = item.getTotalStock().subtract(deduction);

        if (remainingStock.compareTo(BigDecimal.ZERO) < 0) {
            throw new ServiceException(
                    HttpStatus.BAD_REQUEST.value(),
                    "Insufficient stock for " + item.getItemName() + "."
            );
        }

        item.setTotalStock(remainingStock);

        appInventoryItemRepository.save(item);
    }

    private AppInventoryWeeklyStock getAppInventoryWeeklyStock(InventoryItemRequest request, AppInventoryItem item) {

        LocalDate inventoryDate = LocalDateUtils.getLocalDate();
        LocalDate weekStart = inventoryDate.with(
                TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)
        );

        AppInventoryWeeklyStock weeklyStock = new AppInventoryWeeklyStock();

        weeklyStock.setInventoryItem(item);
        weeklyStock.setInventoryUnit(item.getInventoryUnit());
        weeklyStock.setWeekStartDate(weekStart);
        weeklyStock.setWeekEndDate(weekStart.plusDays(6));

        weeklyStock.setDateMonday(weekStart);
        weeklyStock.setDateTuesday(weekStart.plusDays(1));
        weeklyStock.setDateWednesday(weekStart.plusDays(2));
        weeklyStock.setDateThursday(weekStart.plusDays(3));
        weeklyStock.setDateFriday(weekStart.plusDays(4));
        weeklyStock.setDateSaturday(weekStart.plusDays(5));
        weeklyStock.setDateSunday(weekStart.plusDays(6));

        BigDecimal openingStock = request.getOpeningStock() != null
                ? request.getOpeningStock()
                : BigDecimal.ZERO;

        BigDecimal zero = BigDecimal.ZERO;

        // Initialize all daily stock values to zero.
        calendarHelper.initializeMonday(weeklyStock, zero);
        calendarHelper.initializeTuesday(weeklyStock, zero);
        calendarHelper.initializeWednesday(weeklyStock, zero);
        calendarHelper.initializeThursday(weeklyStock, zero);
        calendarHelper.initializeFriday(weeklyStock, zero);
        calendarHelper.initializeSaturday(weeklyStock, zero);
        calendarHelper.initializeSunday(weeklyStock, zero);

        // Set opening stock only on the current inventory date.
        switch (inventoryDate.getDayOfWeek()) {
            case MONDAY -> calendarHelper.initializeMonday(weeklyStock, openingStock);
            case TUESDAY -> calendarHelper.initializeTuesday(weeklyStock, openingStock);
            case WEDNESDAY -> calendarHelper.initializeWednesday(weeklyStock, openingStock);
            case THURSDAY -> calendarHelper.initializeThursday(weeklyStock, openingStock);
            case FRIDAY -> calendarHelper.initializeFriday(weeklyStock, openingStock);
            case SATURDAY -> calendarHelper.initializeSaturday(weeklyStock, openingStock);
            case SUNDAY -> calendarHelper.initializeSunday(weeklyStock, openingStock);
        }

        // All days are initially not finalized.
        weeklyStock.setFinalizedMonday(false);
        weeklyStock.setFinalizedTuesday(false);
        weeklyStock.setFinalizedWednesday(false);
        weeklyStock.setFinalizedThursday(false);
        weeklyStock.setFinalizedFriday(false);
        weeklyStock.setFinalizedSaturday(false);
        weeklyStock.setFinalizedSunday(false);

        return weeklyStock;
    }

    private BigDecimal getCurrentStock(AppInventoryWeeklyStock stock, LocalDate today) {

        return switch (today.getDayOfWeek()) {
            case MONDAY -> Boolean.TRUE.equals(stock.getFinalizedMonday())
                    ? stock.getClosingMonday()
                    : stock.getOpeningMonday();

            case TUESDAY -> Boolean.TRUE.equals(stock.getFinalizedTuesday())
                    ? stock.getClosingTuesday()
                    : stock.getOpeningTuesday();

            case WEDNESDAY -> Boolean.TRUE.equals(stock.getFinalizedWednesday())
                    ? stock.getClosingWednesday()
                    : stock.getOpeningWednesday();

            case THURSDAY -> Boolean.TRUE.equals(stock.getFinalizedThursday())
                    ? stock.getClosingThursday()
                    : stock.getOpeningThursday();

            case FRIDAY -> Boolean.TRUE.equals(stock.getFinalizedFriday())
                    ? stock.getClosingFriday()
                    : stock.getOpeningFriday();

            case SATURDAY -> Boolean.TRUE.equals(stock.getFinalizedSaturday())
                    ? stock.getClosingSaturday()
                    : stock.getOpeningSaturday();

            case SUNDAY -> Boolean.TRUE.equals(stock.getFinalizedSunday())
                    ? stock.getClosingSunday()
                    : stock.getOpeningSunday();
        };
    }
}
