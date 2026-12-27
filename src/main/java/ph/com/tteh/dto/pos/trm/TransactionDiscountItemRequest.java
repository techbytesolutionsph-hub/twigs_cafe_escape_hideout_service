package ph.com.tteh.dto.pos.trm;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class TransactionDiscountItemRequest {

    private Long productId;
    private BigDecimal discountAmount;
}
