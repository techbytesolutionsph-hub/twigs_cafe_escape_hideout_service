package ph.com.tteh.dto.pos.trm;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ph.com.tteh.enums.pos.PaymentMethod;
import ph.com.tteh.enums.pos.TransactionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TransactionDataResponse {

    private Long id;
    private String invoiceNumber;
    private String branchName;
    private String branchAddress;
    private Long customerId;
    private String cashierFullName;
    private LocalDateTime transactionDate;
    private PaymentMethod paymentMethod;

    private List<TransactionItemResponse> items;
    private List<TransactionDiscountResponse> discounts;
    private List<TransactionPaymentResponse> payments;

    private BigDecimal subtotal;
    private BigDecimal discount;
    private BigDecimal withholdingTax;

    private VatBreakdownResponse vatBreakdown;

    private BigDecimal total;
    private BigDecimal cashReceived;
    private BigDecimal change;

    private TransactionStatus status;
    private LocalDateTime createdAt;
    private String createdBy;
}
