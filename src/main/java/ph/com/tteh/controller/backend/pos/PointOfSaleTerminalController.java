package ph.com.tteh.controller.backend.pos;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ph.com.tteh.dto.pos.CategoryResponse;
import ph.com.tteh.dto.pos.ProductResponse;
import ph.com.tteh.dto.pos.trm.TransactionDataResponse;
import ph.com.tteh.dto.pos.trm.TransactionRequest;
import ph.com.tteh.dto.product.InventoryItemRequest;
import ph.com.tteh.dto.response.CommonResponse;
import ph.com.tteh.exception.ServiceException;
import ph.com.tteh.service.api.pos.PointOfSaleTerminalService;
import ph.com.tteh.service.util.logging.LoggingService;
import ph.com.tteh.service.util.uuid.GenerateUUIDService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Point of Sale Terminal Controller")
@RequestMapping("/api/v1/pos")
public class PointOfSaleTerminalController {

    private final PointOfSaleTerminalService pointOfSaleTerminalService;
    private final GenerateUUIDService generateUUIDService;
    private final LoggingService loggingService;

    @GetMapping("/products")
    public ResponseEntity<List<ProductResponse>> getAllPOSProducts(@RequestParam String branchCode) {
        return ResponseEntity.ok(pointOfSaleTerminalService.getAllPOSProducts(branchCode));
    }

    @GetMapping("/product-category")
    public ResponseEntity<List<CategoryResponse>> getAllPOSCategories(@RequestParam String branchCode) {
        return ResponseEntity.ok(pointOfSaleTerminalService.getAllPOSCategories(branchCode));
    }

    @Operation(summary = "Create Transaction")
    @PostMapping("/create-transaction")
    public ResponseEntity<TransactionDataResponse> createTransaction(@RequestBody TransactionRequest request) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        loggingService.info(uuid, this.getClass().getName(), "", "TransactionRequest : " + request.toString());
        return ResponseEntity.status(HttpStatus.CREATED).body(pointOfSaleTerminalService.createTransaction(uuid, request));
    }
}
