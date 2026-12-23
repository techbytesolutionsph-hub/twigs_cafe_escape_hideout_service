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
import ph.com.tteh.enums.product.DailyStockValues;
import ph.com.tteh.enums.product.InventoryHandlingArea;
import ph.com.tteh.enums.product.ItemStatus;
import ph.com.tteh.exception.ServiceException;
import ph.com.tteh.repository.product.*;
import ph.com.tteh.repository.settings.AppBranchRepository;
import ph.com.tteh.service.db.SequenceGeneratorService;
import ph.com.tteh.service.util.CalendarHelper;
import ph.com.tteh.service.util.IdGeneratorUtils;
import ph.com.tteh.service.util.logging.LoggingService;
import ph.com.tteh.service.util.product.ProductCodeGenerator;
import ph.com.tteh.utils.LocalDateUtils;
import ph.com.tteh.utils.ObjectUtils;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class ProductInventoryService {

    private final AppProductRepository appProductRepository;
    private final AppInventoryItemRepository appInventoryItemRepository;
    private final AppInventoryWeeklyStockRepository appInventoryWeeklyStockRepository;
    private final AppProductCategoryRepository appProductCategoryRepository;
    private final AppSupplierRepository appSupplierRepository;
    private final AppBranchRepository appBranchRepository;
    private final SequenceGeneratorService sequenceGeneratorService;
    private final IdGeneratorUtils idGeneratorUtils;
    private final LoggingService loggingService;
    private final CalendarHelper calendarHelper;

    @Transactional
    public CommonResponse createInventoryItem(String uuid, InventoryItemRequest request) throws ServiceException {

        AppBranch branch = this.getBranchByCode(uuid, request.getBranchCode());
        AppCategory category = this.getCategoryByCode(uuid, request.getCategoryCode());

        AppSupplier supplier = Boolean.TRUE.equals(request.getInventoryEnabled())
                ? this.getSupplierBySupplierCode(uuid, request.getSupplierCode())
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

    private AppInventoryWeeklyStock getAppInventoryWeeklyStock(
            InventoryItemRequest request, AppInventoryItem item) {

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

    @Transactional
    public CommonResponse createProduct(String uuid, ProductRequest request) throws ServiceException {

        AppBranch branch = this.getBranchByCode(uuid, request.getBranchCode());
        AppCategory category = this.getCategoryByCode(uuid, request.getCategoryCode());

        AppProduct product = new AppProduct();
        product.setProductName(request.getProductName());
        product.setBranch(branch);
        product.setCategory(category);
        product.setProductUnit(request.getProductUnit());
        if (request.getVariants() == null || request.getVariants().isEmpty()) {
            product.setSellingPrice(request.getSellingPrice());
        } else {
            BigDecimal lowestVariantPrice = request.getVariants().stream()
                    .map(ProductRequest.ProductVariantRequest::getSellingPrice)
                    .min(BigDecimal::compareTo)
                    .orElseThrow(() -> new ServiceException(HttpStatus.BAD_REQUEST.value(), "At least one variant price is required."));

            product.setSellingPrice(lowestVariantPrice);
        }
        product.setCostPrice(request.getCostPrice());

        product.setProductLink(request.getProductLink());
        product.setProductFilename(request.getProductFilename());
        product.setStatus(ItemStatus.ACTIVE);

        /* Save first to generate product ID */
        product = appProductRepository.save(product);

        product.setSku(request.getSku() == null || request.getSku().contains("-XXXXXX")
                ? ProductCodeGenerator.generateSku(request.getCategoryCode(), product.getProductName(), product.getId())
                : request.getSku());

        product.setBarcode(request.getBarcode());

        /* Variants */
        if (request.getVariants() != null && !request.getVariants().isEmpty()) {
            List<AppProductVariant> variants = new ArrayList<>();

            for (ProductRequest.ProductVariantRequest variantRequest : request.getVariants()) {
                AppProductVariant variant = new AppProductVariant();

                variant.setProduct(product);
                variant.setVariantName(variantRequest.getVariantName());
                variant.setSellingPrice(variantRequest.getSellingPrice());
                variant.setStatus(ItemStatus.ACTIVE);

                variants.add(variant);
            }

            product.setVariants(variants);
        }

        appProductRepository.save(product);

        return CommonResponse.builder()
                .returnCode(HttpStatus.CREATED.value())
                .returnMessage("Product created successfully!")
                .build();
    }

    public CommonResponse createProductCategory(String uuid, ProductCategoryRequest request) throws ServiceException {

        String categoryCode = ProductCodeGenerator.generateCategoryCode(request.getCategoryName());

        if (appProductCategoryRepository.existsByCategoryCode(categoryCode)) {
            loggingService.error(uuid, getClass().getName(), "Category code already exists: " + categoryCode, HttpStatus.CONFLICT.value());
            throw new ServiceException(HttpStatus.CONFLICT.value(), "Category code already exists: " + categoryCode);
        }

        AppCategory category = new AppCategory();
        category.setCategoryCode(categoryCode);
        category.setCategoryName(request.getCategoryName());
        category.setDescription(request.getDescription());
        category.setActive(Boolean.TRUE);

        AppCategory saved = appProductCategoryRepository.save(category);

        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("category", saved);

        return CommonResponse.builder()
                .returnCode(HttpStatus.CREATED.value())
                .returnMessage("Category created successfully!")
                .responseBody(responseBody)
                .build();
    }

    public List<ProductResponse> getAllProducts() {
        List<AppProduct> products = appProductRepository.findAll(
                Sort.by(Sort.Direction.DESC, "id")
        );

        List<ProductResponse> responses = new ArrayList<>();
        for (AppProduct product : products) {
            ProductResponse response = ObjectUtils.copyAs(product, ProductResponse.class);

            /* Branch */
            if (product.getBranch() != null) {
                AppBranch branch = product.getBranch();

                response.setBranch(BranchResponse.builder()
                        .branchId(branch.getBranchId())
                        .branchCode(branch.getBranchCode())
                        .branchName(branch.getBranchName())
                        .address(branch.getAddress())
                        .isActive(branch.isActive())
                        .build());
            }

            /* Category */
            if (product.getCategory() != null) {
                AppCategory category = product.getCategory();

                response.setCategory(ProductCategoryResponse.builder()
                        .id(category.getId())
                        .categoryCode(category.getCategoryCode())
                        .categoryName(category.getCategoryName())
                        .description(category.getDescription())
                        .linkedItemsCount(appProductRepository.countByCategory_CategoryCode(category.getCategoryCode()))
                        .active(category.getActive())
                        .build());
            }

            /* Variants */
            if (product.getVariants() != null && !product.getVariants().isEmpty()) {
                response.setVariants(
                        product.getVariants().stream()
                                .map(variant -> {
                                    ProductResponse.ProductVariantResponse variantResponse =
                                            new ProductResponse.ProductVariantResponse();
                                    variantResponse.setId(variant.getId());
                                    variantResponse.setVariantName(variant.getVariantName());
                                    variantResponse.setSellingPrice(variant.getSellingPrice());
                                    variantResponse.setStatus(variant.getStatus());

                                    return variantResponse;
                                })
                                .toList()
                );
            }

            responses.add(response);
        }
        return responses;
    }

    @Transactional
    public CommonResponse updateInventoryItem(String uuid, InventoryItemRequest request)
            throws ServiceException {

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
        }

        item.setTrackExpiration(request.getExpirationDate() != null);

        /* Save Inventory Item */
        appInventoryItemRepository.save(item);

        return CommonResponse.builder()
                .returnCode(HttpStatus.OK.value())
                .returnMessage("Inventory item updated successfully!")
                .build();
    }

    public InventoryItemResponse getInventoryItemResponseBySku(String uuid, String sku) throws ServiceException {
        AppInventoryItem item = this.findInventoryItemBySku(uuid, sku);
        InventoryItemResponse response = ObjectUtils.copyAs(item, InventoryItemResponse.class);
        response.setTotalStock(item.getPurchaseQuantity());
        response.setTotalStockValue(this.calculateTotalStockValue(item));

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

    @Transactional
    public CommonResponse updateProduct(String uuid, ProductRequest request) throws ServiceException {

        AppBranch branch = this.getBranchByCode(uuid, request.getBranchCode());
        AppCategory category = this.getCategoryByCode(uuid, request.getCategoryCode());

        AppProduct product = this.findProductBySku(uuid, request.getSku());
        product.setProductName(request.getProductName());
        product.setBranch(branch);
        product.setCategory(category);
        product.setProductUnit(request.getProductUnit());

        if (request.getVariants() == null || request.getVariants().isEmpty()) {
            product.setSellingPrice(request.getSellingPrice());
        } else {
            BigDecimal lowestVariantPrice = request.getVariants().stream()
                    .map(ProductRequest.ProductVariantRequest::getSellingPrice)
                    .min(BigDecimal::compareTo)
                    .orElseThrow(() -> new ServiceException(HttpStatus.BAD_REQUEST.value(), "At least one variant price is required."));

            product.setSellingPrice(lowestVariantPrice);
        }

        product.setCostPrice(request.getCostPrice());
        product.setProductLink(request.getProductLink());
        product.setProductFilename(request.getProductFilename());
        product.setSku(request.getSku());
        product.setBarcode(request.getBarcode());
        product.setStatus(ItemStatus.ACTIVE);

        /* Variants */
        List<AppProductVariant> variants = new ArrayList<>();

        if (request.getVariants() != null) {
            for (ProductRequest.ProductVariantRequest variantRequest : request.getVariants()) {
                AppProductVariant variant = new AppProductVariant();
                variant.setVariantName(variantRequest.getVariantName());
                variant.setSellingPrice(variantRequest.getSellingPrice());
                variant.setStatus(ItemStatus.ACTIVE);
                variants.add(variant);
            }
        }

        product.updateVariants(variants);

        appProductRepository.save(product);

        return CommonResponse.builder()
                .returnCode(HttpStatus.OK.value())
                .returnMessage("Product updated successfully!")
                .build();
    }

    public ProductResponse getProductBySKU(String uuid, String sku) throws ServiceException {
        AppProduct appProduct = this.findProductBySku(uuid, sku);
        ProductResponse response = ObjectUtils.copyAs(appProduct, ProductResponse.class);

        /* Branch */
        if (appProduct.getBranch() != null) {
            AppBranch branch = appProduct.getBranch();

            response.setBranch(BranchResponse.builder()
                    .branchId(branch.getBranchId())
                    .branchCode(branch.getBranchCode())
                    .branchName(branch.getBranchName())
                    .address(branch.getAddress())
                    .isActive(branch.isActive())
                    .build());
        }

        /* Category */
        if (appProduct.getCategory() != null) {
            AppCategory category = appProduct.getCategory();

            response.setCategory(ProductCategoryResponse.builder()
                    .id(category.getId())
                    .categoryCode(category.getCategoryCode())
                    .categoryName(category.getCategoryName())
                    .description(category.getDescription())
                    .linkedItemsCount(appProductRepository.countByCategory_CategoryCode(category.getCategoryCode()))
                    .active(category.getActive())
                    .build());
        }

        if (appProduct.getVariants() != null && !appProduct.getVariants().isEmpty()) {
            response.setVariants(
                    appProduct.getVariants().stream()
                            .map(variant -> {
                                ProductResponse.ProductVariantResponse variantResponse =
                                        new ProductResponse.ProductVariantResponse();
                                variantResponse.setId(variant.getId());
                                variantResponse.setVariantName(variant.getVariantName());
                                variantResponse.setSellingPrice(variant.getSellingPrice());
                                variantResponse.setStatus(variant.getStatus());

                                return variantResponse;
                            })
                            .toList()
            );
        }
        return response;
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

    public List<ProductCategoryResponse> getAllProductCategories() {

        List<AppCategory> categories = appProductCategoryRepository.findAll(
                Sort.by(Sort.Direction.DESC, "id")
        );

        return categories.stream()
                .map(category -> {
                    ProductCategoryResponse response = ObjectUtils.copyAs(category, ProductCategoryResponse.class);

                    Long categoryId = category.getId();

                    Set<String> linkedSkus = new HashSet<>();
                    linkedSkus.addAll(appProductRepository.findSkusByCategoryId(categoryId));
                    linkedSkus.addAll(appInventoryItemRepository.findSkusByCategoryId(categoryId));

                    long linkedItemsCount = linkedSkus.size();
                    response.setLinkedItemsCount(linkedItemsCount);

                    return response;
                }).toList();
    }

    public ProductIdentifierResponse generateProductIdentifiers(
            String productName,
            String categoryCode) {

        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException("Product name is required.");
        }

        if (categoryCode == null || categoryCode.isBlank()) {
            throw new IllegalArgumentException("Category code is required.");
        }

        String itemCode = ProductCodeGenerator.generateItemCode(productName);

        String sku = String.format("%s-%s-XXXXXX",
                categoryCode.trim().toUpperCase(),
                itemCode);

        String barcode = ProductCodeGenerator.generateBarcodePreview(
                categoryCode,
                productName
        );

        return new ProductIdentifierResponse(sku, barcode);
    }

    public CommonResponse createSupplier(String uuid, AppSupplierRequest request) throws ServiceException {

        long nextUserSeq = sequenceGeneratorService.getSupplierIdNextSequence();
        String supplierCode = idGeneratorUtils.generateSupplierId(nextUserSeq);

        AppSupplier supplier = new AppSupplier();
        supplier.setSupplierName(request.getSupplierName());
        supplier.setContactPerson(request.getContactPerson());
        supplier.setSupplierCode(supplierCode);
        supplier.setAddress(request.getAddress());
        supplier.setEmail(request.getEmail());
        supplier.setPhoneNumber(request.getPhoneNumber());
        supplier.setPaymentTerms(request.getPaymentTerms());
        supplier.setNotes(request.getNotes());
        supplier.setActive(Boolean.TRUE);

        AppSupplier saved = appSupplierRepository.save(supplier);

        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("supplier", saved);

        return CommonResponse.builder()
                .returnCode(HttpStatus.CREATED.value())
                .returnMessage("Supplier created successfully!")
                .responseBody(responseBody)
                .build();
    }

    public List<AppSupplierResponse> getAllProductSuppliers() {
        List<AppSupplier> suppliers = appSupplierRepository.findAll(
                Sort.by(Sort.Direction.DESC, "id")
        );
        return suppliers.stream()
                .map(supplier -> AppSupplierResponse.builder()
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
                        .build())
                .toList();
    }

    @Transactional(readOnly = true)
    public InventoryDailyStockResponse getInventoryDailyStock(String uuid, InventoryDailyStockRequest request) throws ServiceException {
        loggingService.info(uuid, this.getClass().getName(), "", "Branch Code : " + request.getBranchCode());
        AppBranch branch = this.getBranchByCode(uuid, request.getBranchCode());
        loggingService.info(uuid, this.getClass().getName(), "", "Branch Name : " + branch.getBranchName());
        LocalDate inventoryDate = request.getInventoryDate();
        LocalDate weekStartDate = inventoryDate.with(
                TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)
        );

        LocalDate weekEndDate = weekStartDate.plusDays(6);

        // Retrieve active inventory items by branch and optional handling area.
        Set<InventoryHandlingArea> handlingAreas = request.getHandlingAreas();
        List<AppInventoryItem> inventoryItems;

        if (handlingAreas != null && !handlingAreas.isEmpty()) {
            inventoryItems = appInventoryItemRepository
                    .findByBranch_BranchCodeAndInventoryHandlingAreaInAndStatusOrderByItemNameAsc(
                            request.getBranchCode(),
                            handlingAreas,
                            ItemStatus.ACTIVE
                    );
        } else {
            inventoryItems = appInventoryItemRepository
                    .findByBranch_BranchCodeAndStatusOrderByItemNameAsc(
                            request.getBranchCode(),
                            ItemStatus.ACTIVE
                    );
        }

        InventoryDailyStockResponse response = new InventoryDailyStockResponse();

        response.setBranch(BranchResponse.builder()
                        .branchId(branch.getBranchId())
                        .branchCode(branch.getBranchCode())
                        .branchName(branch.getBranchName())
                        .address(branch.getAddress())
                        .isActive(branch.isActive())
                .build());

        response.setInventoryDate(inventoryDate);
        response.setWeekStartDate(weekStartDate);
        response.setWeekEndDate(weekEndDate);
        response.setHandlingAreas(request.getHandlingAreas());

        if (inventoryItems.isEmpty()) {
            response.setItems(new ArrayList<>());
            return response;
        }

        // Retrieve weekly stock records for the selected week.
        List<Long> inventoryItemIds = inventoryItems.stream()
                .map(AppInventoryItem::getId)
                .toList();

        List<AppInventoryWeeklyStock> weeklyStocks =
                appInventoryWeeklyStockRepository
                        .findByInventoryItem_IdInAndWeekStartDate(
                                inventoryItemIds,
                                weekStartDate
                        );

        Map<Long, AppInventoryWeeklyStock> weeklyStockMap = weeklyStocks.stream()
                .collect(Collectors.toMap(
                        stock -> stock.getInventoryItem().getId(),
                        Function.identity()
                ));

        DayOfWeek dayOfWeek = inventoryDate.getDayOfWeek();

        List<InventoryDailyStockResponse.ItemInventoryResponse> items =
                inventoryItems.stream()
                        .map(item -> {

                            AppInventoryWeeklyStock weeklyStock =
                                    weeklyStockMap.get(item.getId());

                            InventoryDailyStockResponse.ItemInventoryResponse itemResponse =
                                    new InventoryDailyStockResponse.ItemInventoryResponse();

                            itemResponse.setInventoryItemId(item.getId());
                            itemResponse.setItemName(item.getItemName());
                            itemResponse.setInventoryUnit(item.getInventoryUnit());

                            if (weeklyStock != null) {

                                // Retrieve the selected day's saved values.
                                DailyStockValues values = calendarHelper.getDailyStockValues(
                                        weeklyStock,
                                        dayOfWeek
                                );

                                boolean finalized = Boolean.TRUE.equals(values.finalized());

                                BigDecimal openingStock = defaultZero(values.opening());
                                BigDecimal addedStock = defaultZero(values.added());
                                BigDecimal wastageStock = defaultZero(values.wastage());
                                BigDecimal adjustmentStock = defaultZero(values.restockQty());
                                BigDecimal closingStock = defaultZero(values.closing());

                                // Use the previous day's finalized closing as opening stock
                                // when the selected day is not finalized.
                                if (!finalized) {
                                    openingStock = defaultZero(
                                            getOpeningStock(item, weeklyStock, inventoryDate)
                                    );

                                    // Unsaved daily stock values should start at zero.
                                    addedStock = BigDecimal.ZERO;
                                    wastageStock = BigDecimal.ZERO;
                                    adjustmentStock = BigDecimal.ZERO;
                                    closingStock = BigDecimal.ZERO;
                                }

                                itemResponse.setOpeningStock(openingStock);
                                itemResponse.setClosingStock(closingStock);

                                // Stock thresholds
                                itemResponse.setMaximumStock(item.getMaximumStock());
                                itemResponse.setLowStock(item.getLowStock());

                                itemResponse.setFinalized(values.finalized());
                                itemResponse.setRemarks(values.remarks());

                            } else {

                                // No weekly record exists yet.
                                BigDecimal openingStock = getOpeningStock(
                                        item,
                                        null,
                                        inventoryDate
                                );

                                itemResponse.setOpeningStock(defaultZero(openingStock));
                                // Stock thresholds
                                itemResponse.setMaximumStock(item.getMaximumStock());
                                itemResponse.setLowStock(item.getLowStock());

                                itemResponse.setClosingStock(BigDecimal.ZERO);
                                itemResponse.setFinalized(Boolean.FALSE);
                                itemResponse.setRemarks(null);
                            }

                            return itemResponse;
                        })
                        .toList();

        response.setItems(items);

        return response;
    }

    @Transactional(readOnly = true)
    public List<InventoryStockAdjustmentItemResponse> getInventoryItemsForAdjustment(String branchCode) {

        LocalDate today = LocalDate.now();
        List<AppInventoryWeeklyStock> stocks = appInventoryWeeklyStockRepository.findAllByDateAndBranch(today, branchCode);

        return stocks.stream()
                .map(stock -> InventoryStockAdjustmentItemResponse.builder()
                        .inventoryItemId(stock.getId())
                        .itemName(stock.getInventoryItem().getItemName())
                        .inventoryUnit(stock.getInventoryItem().getInventoryUnit())
                        .currentStock(getCurrentStock(stock, today))
                        .handlingArea(stock.getInventoryItem().getInventoryHandlingArea())
                        .build())
                .toList();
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

    private AppBranch getBranchByCode(String uuid, String branchCode) throws ServiceException {
        AppBranch branch = appBranchRepository.findByBranchCode(branchCode);
        if (branch == null) {
            loggingService.error(uuid, getClass().getName(), "Item branch not found with branch code: " +
                    branchCode, HttpStatus.NOT_FOUND.value());
            throw new ServiceException(HttpStatus.NOT_FOUND.value(), "Item branch not found.");
        }
        return branch;
    }

    private AppCategory getCategoryByCode(String uuid, String categoryCode) throws ServiceException {
        AppCategory category = appProductCategoryRepository.findByCategoryCode(categoryCode);
        if (category == null) {
            loggingService.error(uuid, getClass().getName(), "Item category not found with branch code: " +
                    categoryCode, HttpStatus.NOT_FOUND.value());
            throw new ServiceException(HttpStatus.NOT_FOUND.value(), "Item category not found.");
        }
        return category;
    }

    private AppSupplier getSupplierBySupplierCode(String uuid, String supplierCode) throws ServiceException {
        AppSupplier supplier = appSupplierRepository.findBySupplierCode(supplierCode);
        if (supplierCode == null) {
            loggingService.error(uuid, getClass().getName(), "Item supplier not found with supplier code: " +
                    supplierCode, HttpStatus.NOT_FOUND.value());
            throw new ServiceException(HttpStatus.NOT_FOUND.value(), "Item supplier not found.");
        }
        return supplier;
    }

    public CommonResponse deactivateProduct(String uuid, String sku) throws ServiceException {

        AppProduct appProduct = this.findProductBySku(uuid, sku);
        appProduct.setStatus(ItemStatus.INACTIVE);
        appProductRepository.save(appProduct);

        AppInventoryItem item = appInventoryItemRepository.findBySku(sku);
        if (item != null) {
            item.setStatus(ItemStatus.INACTIVE);
            appInventoryItemRepository.save(item);
        }

        return CommonResponse.builder()
                .returnCode(HttpStatus.OK.value())
                .returnMessage("Product SKU " + sku + " has been disabled.")
                .build();
    }

    public CommonResponse activateProduct(String uuid, String sku) throws ServiceException {

        AppProduct appProduct = this.findProductBySku(uuid, sku);
        appProduct.setStatus(ItemStatus.ACTIVE);
        appProductRepository.save(appProduct);

        AppInventoryItem item = appInventoryItemRepository.findBySku(sku);
        if (item != null) {
            item.setStatus(ItemStatus.ACTIVE);
            appInventoryItemRepository.save(item);
        }

        return CommonResponse.builder()
                .returnCode(HttpStatus.OK.value())
                .returnMessage("Product SKU " + sku + " has been enabled.")
                .build();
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

    public AppProduct findProductBySku(String uuid, String sku) throws ServiceException {
        AppProduct appProduct = appProductRepository.findBySku(sku);

        if (appProduct == null) {
            loggingService.error(uuid, getClass().getName(), "Product not found with product SKU: " +
                    sku, HttpStatus.NOT_FOUND.value());
            throw new ServiceException(HttpStatus.NOT_FOUND.value(), "Product not found.");
        }
        return appProduct;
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

    public long countAllProducts(){
        return appProductRepository.countAllProducts();
    }

    public long countAllProductsByStatus(ItemStatus status){
        return appProductRepository.countByStatus(status);
    }

    public long countUniqueCategoryCodes(){
        return appProductRepository.countUniqueCategoryCodes();
    }

    private BigDecimal calculateTotalStockValue(AppInventoryItem item) {

        if (item.getPurchaseQuantity() == null
                || item.getPurchaseUnitCost() == null) {
            return BigDecimal.ZERO;
        }

        return item.getPurchaseQuantity()
                .multiply(item.getPurchaseUnitCost());
    }

    private BigDecimal getOpeningStock(AppInventoryItem item,
            AppInventoryWeeklyStock weeklyStock, LocalDate inventoryDate) {

        DayOfWeek currentDay = inventoryDate.getDayOfWeek();

        // Monday: get previous week's Sunday closing.
        if (currentDay == DayOfWeek.MONDAY) {

            LocalDate previousWeekStart = inventoryDate
                    .minusWeeks(1)
                    .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

            AppInventoryWeeklyStock previousWeekStock = appInventoryWeeklyStockRepository
                            .findByInventoryItem_IdAndWeekStartDate(
                                    item.getId(),
                                    previousWeekStart
                            )
                            .orElse(null);

            if (previousWeekStock != null
                    && Boolean.TRUE.equals(previousWeekStock.getFinalizedSunday())) {

                return defaultZero(previousWeekStock.getClosingSunday());
            }

        } else if (weeklyStock != null) {

            // Tuesday through Sunday: get previous day's closing.
            DailyStockValues previousDayValues =
                    calendarHelper.getDailyStockValues(
                            weeklyStock,
                            currentDay.minus(1)
                    );

            if (Boolean.TRUE.equals(previousDayValues.finalized())) {
                return defaultZero(previousDayValues.closing());
            }
        }

        // Fallback to the item's initial opening stock.
        return defaultZero(item.getOpeningStock());
    }

    private BigDecimal defaultZero(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}
