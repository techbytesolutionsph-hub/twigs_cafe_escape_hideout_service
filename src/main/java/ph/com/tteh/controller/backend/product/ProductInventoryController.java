package ph.com.tteh.controller.backend.product;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ph.com.tteh.dto.product.AppSupplierRequest;
import ph.com.tteh.dto.product.ProductCategoryRequest;
import ph.com.tteh.dto.product.ProductIdentifierResponse;
import ph.com.tteh.dto.product.ProductRequest;
import ph.com.tteh.dto.response.CommonResponse;
import ph.com.tteh.exception.ServiceException;
import ph.com.tteh.service.api.product.ProductInventoryService;
import ph.com.tteh.service.util.logging.LoggingService;
import ph.com.tteh.service.util.uuid.GenerateUUIDService;

@RestController
@RequiredArgsConstructor
@Tag(name = "Settings Controller")
@RequestMapping("/api/v1/product-inventory")
public class ProductInventoryController {

    private final ProductInventoryService productInventoryService;
    private final GenerateUUIDService generateUUIDService;
    private final LoggingService loggingService;

    @Operation(summary = "Create Product")
    @PostMapping("/create-product")
    public ResponseEntity<CommonResponse> createProduct(@Valid @RequestBody ProductRequest request) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        loggingService.info(uuid, this.getClass().getName(), "", "ProductRequest : " + request.toString());
        return ResponseEntity.status(HttpStatus.CREATED).body(productInventoryService.createProduct(uuid, request));
    }

    @Operation(summary = "Create Category")
    @PostMapping("/create-category")
    public ResponseEntity<CommonResponse> createProductCategory(@Valid @RequestBody ProductCategoryRequest request) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        loggingService.info(uuid, this.getClass().getName(), "", "ProductCategoryRequest : " + request.toString());
        return ResponseEntity.status(HttpStatus.CREATED).body(productInventoryService.createProductCategory(uuid, request));
    }

    @Operation(summary = "Generate Product Identifiers")
    @GetMapping("/generate-product-identifiers")
    public ResponseEntity<ProductIdentifierResponse> generateProductIdentifiers(
            @RequestParam String productName, @RequestParam String categoryCode) {
        return ResponseEntity.ok(productInventoryService.generateProductIdentifiers(productName, categoryCode));
    }

    @Operation(summary = "Create Supplier")
    @PostMapping("/create-supplier")
    public ResponseEntity<CommonResponse> createSupplier(@Valid @RequestBody AppSupplierRequest request) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        loggingService.info(uuid, this.getClass().getName(), "", "AppSupplierRequest : " + request.toString());
        return ResponseEntity.status(HttpStatus.CREATED).body(productInventoryService.createSupplier(uuid, request));
    }
}
