
package ph.com.tteh.dto.product;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import ph.com.tteh.enums.product.InventoryHandlingArea;

import java.time.LocalDate;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(
        name = "InventoryDailyStockRequest",
        description = "Request parameters for retrieving daily inventory stock records."
)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class InventoryDailyStockRequest {

    private Long id;

    @Schema(
            description = "Branch code used to filter inventory items.",
            example = "TTEH_PAGBILAO_BRANCH",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String branchCode;

    @Schema(
            description = "Date of the daily inventory record.",
            type = "string",
            format = "date",
            example = "2026-12-15",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private LocalDate inventoryDate;

    @Schema(
            description = "Comma-separated inventory handling areas. Leave null or empty to retrieve all handling areas.",
            example = "KITCHEN,BAR",
            nullable = true,
            requiredMode = Schema.RequiredMode.NOT_REQUIRED
    )
    private Set<InventoryHandlingArea> handlingAreas;
}