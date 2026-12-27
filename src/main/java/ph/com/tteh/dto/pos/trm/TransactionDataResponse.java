package ph.com.tteh.dto.pos.trm;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TransactionDataResponse {

    private Long transactionId;
    private String invoiceNumber;
    private String branchCode;
    private Long terminalId;
    private Long customerId;
    private LocalDateTime transactionDate;
    private String paymentMethod;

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

    private String status;
    private LocalDateTime createdAt;
}
