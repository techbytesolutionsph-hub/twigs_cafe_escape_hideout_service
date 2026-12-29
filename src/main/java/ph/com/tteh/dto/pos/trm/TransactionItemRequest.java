package ph.com.tteh.dto.pos.trm;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import ph.com.tteh.enums.pos.TaxType;

import java.math.BigDecimal;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TransactionItemRequest {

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
