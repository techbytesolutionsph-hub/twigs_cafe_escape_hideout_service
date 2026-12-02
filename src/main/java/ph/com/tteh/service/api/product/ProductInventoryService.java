package ph.com.tteh.service.api.product;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import ph.com.tteh.dto.product.*;
import ph.com.tteh.dto.response.CommonResponse;
import ph.com.tteh.entity.product.AppCategory;
import ph.com.tteh.entity.product.AppSupplier;
import ph.com.tteh.exception.ServiceException;
import ph.com.tteh.repository.product.AppInventoryItemRepository;
import ph.com.tteh.repository.product.AppProductCategoryRepository;
import ph.com.tteh.repository.product.AppProductRepository;
import ph.com.tteh.repository.product.AppSupplierRepository;
import ph.com.tteh.service.db.SequenceGeneratorService;
import ph.com.tteh.service.util.IdGeneratorUtils;
import ph.com.tteh.service.util.logging.LoggingService;
import ph.com.tteh.service.util.product.ProductCodeGenerator;
import ph.com.tteh.utils.ObjectUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@Service
public class ProductInventoryService {

    private final AppProductRepository appProductRepository;
    private final AppInventoryItemRepository appInventoryItemRepository;
    private final AppProductCategoryRepository appProductCategoryRepository;
    private final AppSupplierRepository appSupplierRepository;
    private final SequenceGeneratorService sequenceGeneratorService;
    private final IdGeneratorUtils idGeneratorUtils;
    private final LoggingService loggingService;

    public CommonResponse createProduct(String uuid, ProductRequest request){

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

    public List<ProductCategoryResponse> getAllProductCategories() {

        List<AppCategory> categories = appProductCategoryRepository.findAll(
                Sort.by(Sort.Direction.DESC, "id")
        );

        return categories.stream()
                .map(category -> {
                    ProductCategoryResponse response = ObjectUtils.copyAs(category, ProductCategoryResponse.class);

                    Long categoryId = category.getId();
                    long productCount = appProductRepository.countByCategory_Id(categoryId);
                    long inventoryCount = appInventoryItemRepository.countByCategory_Id(categoryId);
                    loggingService.info("", this.getClass().getName(), "", "productCount : " + productCount + ", inventoryCount : " + inventoryCount);
                    response.setLinkedItemsCount(productCount + inventoryCount);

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
}
