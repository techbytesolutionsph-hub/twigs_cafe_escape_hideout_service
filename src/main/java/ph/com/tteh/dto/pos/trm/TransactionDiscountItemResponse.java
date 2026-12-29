package ph.com.tteh.dto.pos.trm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionDiscountItemResponse {

    private Long id;
    private Long productId;
    private BigDecimal discountAmount;
}
