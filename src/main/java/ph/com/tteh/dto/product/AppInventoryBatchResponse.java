package ph.com.tteh.dto.product;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppInventoryBatchResponse {

    private Long id;
    private BigDecimal quantityReceived;
    private BigDecimal quantityRemaining;
    private BigDecimal unitCost;
    private LocalDate expirationDate;

    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
}
