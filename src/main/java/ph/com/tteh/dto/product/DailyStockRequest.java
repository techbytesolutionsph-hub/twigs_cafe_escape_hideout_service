package ph.com.tteh.dto.product;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;
import java.util.List;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class DailyStockRequest {

    @NotBlank(message = "Branch code is required.")
    private String branchCode;

    @NotNull(message = "Finalized status is required.")
    private Boolean finalized;

    @NotNull(message = "Inventory date is required.")
    private LocalDate inventoryDate;

    @NotNull(message = "Inventory week start date is required.")
    private LocalDate weekStartDate;

    @NotNull(message = "Inventory week end date is required.")
    private LocalDate weekEndDate;

    @NotEmpty(message = "No inventory items submitted.")
    @Valid
    private List<DailyStockItemRequest> items;
}
