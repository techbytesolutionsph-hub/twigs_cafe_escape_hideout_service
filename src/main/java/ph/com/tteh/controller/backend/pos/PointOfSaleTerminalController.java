package ph.com.tteh.controller.backend.pos;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ph.com.tteh.dto.pos.CategoryResponse;
import ph.com.tteh.dto.pos.ProductResponse;
import ph.com.tteh.service.api.pos.PointOfSaleTerminalService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Point of Sale Terminal Controller")
@RequestMapping("/api/v1/pos")
public class PointOfSaleTerminalController {

    private final PointOfSaleTerminalService pointOfSaleTerminalService;

    @GetMapping("/products")
    public ResponseEntity<List<ProductResponse>> getAllPOSProducts(@RequestParam String branchCode) {
        return ResponseEntity.ok(pointOfSaleTerminalService.getAllPOSProducts(branchCode));
    }

    @GetMapping("/product-category")
    public ResponseEntity<List<CategoryResponse>> getAllPOSCategories(@RequestParam String branchCode) {
        return ResponseEntity.ok(pointOfSaleTerminalService.getAllPOSCategories(branchCode));
    }

}
