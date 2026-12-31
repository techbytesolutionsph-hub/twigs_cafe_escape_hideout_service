package ph.com.tteh.dto.pos.trm;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import ph.com.tteh.enums.pos.PaymentMethod;
import ph.com.tteh.enums.pos.TransactionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TransactionRequest {

    private String branchCode;
    private Long customerId;
    private String cashierFullName;
    private LocalDateTime transactionDate;
    private PaymentMethod paymentMethod;

    private DeviceDetailsRequest deviceDetails;
    private Long orderId;

    private List<TransactionItemRequest> items;
    private List<TransactionDiscountRequest> discounts;
    private List<TransactionPaymentRequest> payments;

    private BigDecimal subtotal;
    private BigDecimal discount;
    private BigDecimal withholdingTax;

    private VatBreakdownRequest vatBreakdown;

    private BigDecimal total;
    private BigDecimal cashReceived;
    private BigDecimal change;
    private TransactionStatus status;
}
