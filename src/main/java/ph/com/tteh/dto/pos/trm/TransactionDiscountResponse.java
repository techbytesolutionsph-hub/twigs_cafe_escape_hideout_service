package ph.com.tteh.dto.pos.trm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionDiscountResponse {

    private Long discountId;
    private String discountType;
    private String valueType;
    private BigDecimal discountValue;
    private BigDecimal discountAmount;
    private String customerName;
    private String customerIdNumber;

    private List<TransactionDiscountItemResponse> items;
}
