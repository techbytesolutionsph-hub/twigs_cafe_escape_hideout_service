package ph.com.tteh.controller.backend.product;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ph.com.tteh.dto.product.*;
import ph.com.tteh.dto.response.CommonResponse;
import ph.com.tteh.exception.ServiceException;
import ph.com.tteh.service.api.product.DailyInventoryService;
import ph.com.tteh.service.api.product.InventoryItemService;
import ph.com.tteh.service.api.product.ProductInventoryService;
import ph.com.tteh.service.util.logging.LoggingService;
import ph.com.tteh.service.util.uuid.GenerateUUIDService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Product/Item Inventory Controller")
@RequestMapping("/api/v1/product-inventory")
public class ProductInventoryController {

    private final ProductInventoryService productInventoryService;
    private final InventoryItemService inventoryItemService;
    private final DailyInventoryService dailyInventoryService;
    private final GenerateUUIDService generateUUIDService;
    private final LoggingService loggingService;

    @Operation(summary = "Create Inventory Item")
    @PostMapping("/create-item")
    public ResponseEntity<CommonResponse> createInventoryItem(@Valid @RequestBody InventoryItemRequest request) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        loggingService.info(uuid, this.getClass().getName(), "", "InventoryItemRequest : " + request.toString());
        return ResponseEntity.status(HttpStatus.CREATED).body(inventoryItemService.createInventoryItem(uuid, request));
    }

    @Operation(summary = "Get Inventory Item by SKU")
    @GetMapping("/get-inventory-items")
    public ResponseEntity<List<InventoryItemResponse>> getAllInventoryItems() {
        return ResponseEntity.ok(inventoryItemService.getAllInventoryItems());
    }

    @Operation(summary = "Get All Inventory Items by SKU")
    @GetMapping("/get-inventory-item-by-sku")
    public ResponseEntity<InventoryItemResponse> getInventoryItemResponseBySku(@RequestParam("sku") String sku) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        loggingService.info(uuid, this.getClass().getName(), "", "Item SKU : " + sku);
        return ResponseEntity.ok(inventoryItemService.getInventoryItemResponseBySku(uuid, sku));
    }

    @Operation(summary = "Get All Inventory Items by Branch")
    @GetMapping("/get-inventory-item-by-branch")
    public ResponseEntity<List<InventoryStockAdjustmentItemResponse>> getInventoryItemsForAdjustment(@RequestParam("branchCode") String branchCode) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        loggingService.info(uuid, this.getClass().getName(), "", "Branch code : " + branchCode);
        return ResponseEntity.ok(inventoryItemService.getInventoryItemsForAdjustment(branchCode));
    }

    @Operation(summary = "Update Inventory Item")
    @PutMapping("/update-item")
    public ResponseEntity<CommonResponse> updateInventoryItem(@Valid @RequestBody InventoryItemRequest request) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        loggingService.info(uuid, this.getClass().getName(), "", "InventoryItemRequest : " + request.toString());
        return ResponseEntity.ok(inventoryItemService.updateInventoryItem(uuid, request));
    }

    @Operation(summary = "Deactivate Item")
    @PutMapping("/deactivate-item")
    public ResponseEntity<CommonResponse> deactivateItem(@RequestParam("sku") String sku) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        loggingService.info(uuid, this.getClass().getName(), "", "Item SKU : " + sku);
        return ResponseEntity.ok(inventoryItemService.deactivateItem(uuid, sku));
    }

    @Operation(summary = "Activate Item")
    @PutMapping("/activate-item")
    public ResponseEntity<CommonResponse> activateItem(@RequestParam("sku") String sku) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        loggingService.info(uuid, this.getClass().getName(), "", "Item SKU : " + sku);
        return ResponseEntity.ok(inventoryItemService.activateItem(uuid, sku));
    }

    @Operation(summary = "Create Product")
    @PostMapping("/create-product")
    public ResponseEntity<CommonResponse> createProduct(@Valid @RequestBody ProductRequest request) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        loggingService.info(uuid, this.getClass().getName(), "", "ProductRequest : " + request.toString());
        return ResponseEntity.status(HttpStatus.CREATED).body(productInventoryService.createProduct(uuid, request));
    }

    @Operation(summary = "Get All Products")
    @GetMapping("/get-products")
    public ResponseEntity<List<ProductResponse>> getAllProducts() {
        return ResponseEntity.ok(productInventoryService.getAllProducts());
    }

    @Operation(summary = "Get Product by SKU")
    @GetMapping("/get-product-by-sku")
    public ResponseEntity<ProductResponse> getAllProducts(@RequestParam("sku") String sku) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        return ResponseEntity.ok(productInventoryService.getProductBySKU(uuid, sku));
    }

    @Operation(summary = "Update Product")
    @PutMapping("/update-product")
    public ResponseEntity<CommonResponse> updateProduct(@Valid @RequestBody ProductRequest request) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        loggingService.info(uuid, this.getClass().getName(), "", "ProductRequest : " + request.toString());
        return ResponseEntity.ok(productInventoryService.updateProduct(uuid, request));
    }

    @Operation(summary = "Deactivate Product")
    @PutMapping("/deactivate-product")
    public ResponseEntity<CommonResponse> deactivateProduct(@RequestParam("sku") String sku) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        loggingService.info(uuid, this.getClass().getName(), "", "Product SKU : " + sku);
        return ResponseEntity.ok(productInventoryService.deactivateProduct(uuid, sku));
    }

    @Operation(summary = "Activate Product")
    @PutMapping("/activate-product")
    public ResponseEntity<CommonResponse> activateProduct(@RequestParam("sku") String sku) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        loggingService.info(uuid, this.getClass().getName(), "", "Product SKU : " + sku);
        return ResponseEntity.ok(productInventoryService.activateProduct(uuid, sku));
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

    @Operation(summary = "Save or Update Daily Inventory Form")
    @PostMapping("/save-update-daily-inventory-form")
    public ResponseEntity<CommonResponse> saveOrUpdateDailyInventoryForm(@Valid @RequestBody DailyStockRequest request) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        loggingService.info(uuid, this.getClass().getName(), "", "DailyStockRequest : " + request.toString());
        return ResponseEntity.ok(dailyInventoryService.saveOrUpdateDailyInventoryForm(uuid, request));
    }

    @Operation(summary = "Get Daily Stocks")
    @GetMapping("/daily-stock")
    public ResponseEntity<InventoryDailyStockResponse> getInventoryDailyStock(@Valid @ModelAttribute InventoryDailyStockRequest request) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        loggingService.info(uuid, this.getClass().getName(), "", "InventoryDailyStockRequest : " + request.toString());
        return ResponseEntity.ok(dailyInventoryService.getInventoryDailyStock(uuid, request));
    }

    @Operation(summary = "Add Stock Adjustment")
    @PostMapping("/add-stock-adjustment")
    public ResponseEntity<CommonResponse> addStockAdjustment(@Valid @RequestBody StockAdjustmentRequest request) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        loggingService.info(uuid, this.getClass().getName(), "", "StockAdjustmentRequest : " + request.toString());
        return ResponseEntity.ok(dailyInventoryService.addStockAdjustment(uuid, request));
    }

    @Operation(summary = "Get Stock Adjustments")
    @GetMapping("/get-stock-adjustments")
    public ResponseEntity<List<StockAdjustmentResponse>> getAllStockAdjustments(){
        return ResponseEntity.ok(inventoryItemService.getAllStockAdjustments());
    }
}
