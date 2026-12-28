package ph.com.tteh.dto.pos.trm;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import ph.com.tteh.enums.pos.AppliesTo;
import ph.com.tteh.enums.pos.DiscountCategory;
import ph.com.tteh.enums.pos.DiscountType;
import ph.com.tteh.enums.pos.DiscountValueType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TransactionDiscountRequest {

    private DiscountType discountType;
    private DiscountValueType valueType;
    private BigDecimal discountValue;
    private BigDecimal discountAmount;
    private AppliesTo appliesTo;
    private DiscountCategory discountCategory;
    private String customerName;
    private String customerIdNumber;
    private String customerAddress;
    private String customerTin;
    private LocalDate childBirthDate;
    private BigDecimal verifiedAnnualIncome;
    private BigDecimal bnpcWeeklyPurchases;
    private Boolean bnpcFourKindsVerified;

    private List<TransactionDiscountItemRequest> items;
}
