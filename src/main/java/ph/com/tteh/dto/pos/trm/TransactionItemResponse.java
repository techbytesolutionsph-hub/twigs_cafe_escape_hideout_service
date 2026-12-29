package ph.com.tteh.dto.pos.trm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ph.com.tteh.enums.pos.TaxType;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionItemResponse {

    private Long productId;
    private String name;
    private String variantName;
    private BigDecimal quantity;
    private BigDecimal unitPrice;
    private TaxType taxType;
    private BigDecimal grossAmount;
    private BigDecimal discountAmount;
    private BigDecimal netAmount;
}
