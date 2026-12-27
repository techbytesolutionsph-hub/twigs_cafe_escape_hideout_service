package ph.com.tteh.dto.pos.trm;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import ph.com.tteh.enums.pos.DiscountType;
import ph.com.tteh.enums.pos.DiscountValueType;

import java.math.BigDecimal;
import java.util.List;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class TransactionDiscountRequest {

    private DiscountType discountType;
    private DiscountValueType valueType;
    private BigDecimal discountValue;
    private BigDecimal discountAmount;
    private String customerName;
    private String customerIdNumber;

    private List<TransactionDiscountItemRequest> items;
}
