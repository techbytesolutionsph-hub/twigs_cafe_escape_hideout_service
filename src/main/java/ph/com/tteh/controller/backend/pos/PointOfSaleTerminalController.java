package ph.com.tteh.controller.backend.pos;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ph.com.tteh.dto.pos.CategoryResponse;
import ph.com.tteh.dto.pos.ProductResponse;
import ph.com.tteh.dto.pos.order.AppPosOrderResponse;
import ph.com.tteh.dto.pos.order.SaveOrderRequest;
import ph.com.tteh.dto.pos.trm.TransactionDataResponse;
import ph.com.tteh.dto.pos.trm.TransactionRequest;
import ph.com.tteh.exception.ServiceException;
import ph.com.tteh.service.api.pos.PointOfSaleTerminalService;
import ph.com.tteh.service.api.pos.PosOrderService;
import ph.com.tteh.service.util.logging.LoggingService;
import ph.com.tteh.service.util.uuid.GenerateUUIDService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Point of Sale Terminal Controller")
@RequestMapping("/api/v1/pos")
public class PointOfSaleTerminalController {

    private final PointOfSaleTerminalService pointOfSaleTerminalService;
    private final GenerateUUIDService generateUUIDService;
    private final LoggingService loggingService;
    private final PosOrderService posOrderService;

    @Operation(summary = "Get All Products")
    @GetMapping("/products")
    public ResponseEntity<List<ProductResponse>> getAllPOSProducts(@RequestParam String branchCode) {
        return ResponseEntity.ok(pointOfSaleTerminalService.getAllPOSProducts(branchCode));
    }

    @Operation(summary = "Get Product Categories")
    @GetMapping("/product-category")
    public ResponseEntity<List<CategoryResponse>> getAllPOSCategories(@RequestParam String branchCode) {
        return ResponseEntity.ok(pointOfSaleTerminalService.getAllPOSCategories(branchCode));
    }

    @Operation(summary = "Save Order")
    @PostMapping("/save-order")
    public ResponseEntity<AppPosOrderResponse> saveOrder(@RequestBody SaveOrderRequest request) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        loggingService.info(uuid, this.getClass().getName(), "", "SaveOrderRequest : " + request.toString());
        return ResponseEntity.status(HttpStatus.CREATED).body(posOrderService.saveOrder(uuid, request));
    }

    @Operation(summary = "Get Orders")
    @GetMapping("/get-orders")
    public ResponseEntity<List<AppPosOrderResponse>> getOrders(@RequestParam String branchCode,
            @RequestParam(required = false, defaultValue = "PENDING") String status) {
        List<AppPosOrderResponse> response = posOrderService.getOrders(branchCode, status);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get Order By ID")
    @GetMapping("/get-orders/{orderId}")
    public ResponseEntity<AppPosOrderResponse> getOrderById(@PathVariable Long orderId, @RequestParam String branchCode) throws ServiceException {
        return ResponseEntity.ok(posOrderService.getOrderById(orderId, branchCode));
    }

    @PutMapping("/update-order/{orderId}")
    public ResponseEntity<AppPosOrderResponse> updateOrder(@PathVariable Long orderId, @RequestBody SaveOrderRequest request) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        loggingService.info(uuid, this.getClass().getName(), "", "SaveOrderRequest : " + request.toString());
        return ResponseEntity.ok(posOrderService.updateOrder(uuid, orderId, request));
    }

    @Operation(summary = "Cancel Order")
    @PutMapping("/cancel-order/{orderId}")
    public ResponseEntity<AppPosOrderResponse> cancelOrder(@PathVariable Long orderId, @RequestParam String branchCode) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        loggingService.info(uuid, this.getClass().getName(),"","Cancel Order ID : " + orderId);
        return ResponseEntity.ok(posOrderService.cancelOrder(uuid, orderId, branchCode));
    }

    @Operation(summary = "Create Transaction")
    @PostMapping("/create-transaction")
    public ResponseEntity<TransactionDataResponse> createTransaction(@RequestBody TransactionRequest request) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        loggingService.info(uuid, this.getClass().getName(), "", "TransactionRequest : " + request.toString());
        return ResponseEntity.status(HttpStatus.CREATED).body(pointOfSaleTerminalService.createTransaction(uuid, request));
    }

    @Operation(summary = "Get Transactions")
    @GetMapping("/get-transactions")
    public ResponseEntity<List<TransactionDataResponse>> getSuccessfulTransactions(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        return ResponseEntity.ok(pointOfSaleTerminalService.getSuccessfulTransactions(startDate, endDate));
    }
}
