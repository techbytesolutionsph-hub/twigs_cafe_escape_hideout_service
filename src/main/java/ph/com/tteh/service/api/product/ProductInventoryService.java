package ph.com.tteh.service.api.product;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import ph.com.tteh.dto.product.*;
import ph.com.tteh.dto.response.CommonResponse;
import ph.com.tteh.entity.product.*;
import ph.com.tteh.entity.user.AppBranch;
import ph.com.tteh.enums.product.ItemStatus;
import ph.com.tteh.exception.ServiceException;
import ph.com.tteh.repository.product.*;
import ph.com.tteh.repository.settings.AppBranchRepository;
import ph.com.tteh.service.db.SequenceGeneratorService;
import ph.com.tteh.service.util.IdGeneratorUtils;
import ph.com.tteh.service.util.logging.LoggingService;
import ph.com.tteh.service.util.product.ProductCodeGenerator;
import ph.com.tteh.utils.ObjectUtils;

import java.math.BigDecimal;
import java.util.*;

@RequiredArgsConstructor
@Service
public class ProductInventoryService {

    private final AppProductRepository appProductRepository;
    private final AppInventoryItemRepository appInventoryItemRepository;
    private final AppInventoryBatchRepository appInventoryBatchRepository;
    private final AppProductCategoryRepository appProductCategoryRepository;
    private final AppSupplierRepository appSupplierRepository;
    private final AppBranchRepository appBranchRepository;
    private final SequenceGeneratorService sequenceGeneratorService;
    private final IdGeneratorUtils idGeneratorUtils;
    private final LoggingService loggingService;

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
        item.setItemSource(request.getItemSource());
        item.setDescription(request.getDescription());

        item.setInventoryUnit(request.getInventoryUnit());
        item.setOpeningStock(request.getOpeningStock());
        item.setLowStock(request.getLowStock());
        item.setStorageLocation(request.getStorageLocation());

        if (Boolean.TRUE.equals(request.getInventoryEnabled())) {
            item.setPreferredSupplier(supplier);
            item.setPurchaseUnit(request.getPurchaseUnit());
            item.setUnitCost(request.getUnitCost());
            item.setConversionQuantity(request.getConversionQuantity());

            item.setDeliveryDate(request.getDeliveryDate());
            item.setInvoiceNumber(request.getInvoiceNumber());
            item.setManufacturingDate(request.getManufacturingDate());
            item.setExpirationDate(request.getExpirationDate());
            item.setTrackExpiration(Boolean.TRUE);
        } else {
            item.setTrackExpiration(Boolean.FALSE);
        }

        item.setItemLink(request.getItemLink());
        item.setItemFilename(request.getItemFilename());

        item.setTrackStock(Boolean.TRUE);
        item.setStatus(ItemStatus.ACTIVE);

        item = appInventoryItemRepository.save(item);

        item.setSku(ProductCodeGenerator.generateSku(
                request.getCategoryCode(),
                item.getItemName(),
                item.getId()
        ));
        item.setBarcode(request.getBarcode());

        item = appInventoryItemRepository.save(item);

        /* Initial Inventory Batch */
        if (request.getOpeningStock() != null
                && request.getOpeningStock().compareTo(BigDecimal.ZERO) > 0) {

            AppInventoryBatch batch = new AppInventoryBatch();
            batch.setInventoryItem(item);
            batch.setQuantityReceived(request.getOpeningStock());
            batch.setQuantityRemaining(request.getOpeningStock());

            batch.setUnitCost(Boolean.TRUE.equals(request.getInventoryEnabled())
                    && request.getUnitCost() != null
                    ? request.getUnitCost()
                    : BigDecimal.ZERO);

            batch.setExpirationDate(Boolean.TRUE.equals(request.getInventoryEnabled())
                    ? request.getExpirationDate()
                    : null);

            appInventoryBatchRepository.save(batch);
        }

        return CommonResponse.builder()
                .returnCode(HttpStatus.CREATED.value())
                .returnMessage("Inventory item created successfully!")
                .build();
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

            /* Inventory Batches */
            if (item.getInventoryBatches() != null) {
                response.setInventoryBatches(
                        item.getInventoryBatches().stream()
                                .map(batch -> AppInventoryBatchResponse.builder()
                                        .id(batch.getId())
                                        .quantityReceived(batch.getQuantityReceived())
                                        .quantityRemaining(batch.getQuantityRemaining())
                                        .unitCost(batch.getUnitCost())
                                        .expirationDate(batch.getExpirationDate())
                                        .createdAt(batch.getCreatedAt())
                                        .createdBy(batch.getCreatedBy())
                                        .updatedAt(batch.getUpdatedAt())
                                        .updatedBy(batch.getUpdatedBy())
                                        .build())
                                .toList()
                );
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
        return ObjectUtils.copyListAs(suppliers, AppSupplierResponse.class);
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

        return CommonResponse.builder()
                .returnCode(HttpStatus.OK.value())
                .returnMessage("Product SKU " + sku + " has been disabled.")
                .build();
    }

    public CommonResponse activateProduct(String uuid, String sku) throws ServiceException {

        AppProduct appProduct = this.findProductBySku(uuid, sku);

        appProduct.setStatus(ItemStatus.ACTIVE);
        appProductRepository.save(appProduct);

        return CommonResponse.builder()
                .returnCode(HttpStatus.OK.value())
                .returnMessage("Product SKU " + sku + " has been enabled.")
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
}
