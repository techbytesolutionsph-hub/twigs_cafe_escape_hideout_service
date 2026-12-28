package ph.com.tteh.dto.pos.trm;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import ph.com.tteh.enums.pos.PaymentMethod;

import java.math.BigDecimal;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TransactionPaymentRequest {

    private PaymentMethod paymentMethod;
    private String paymentProvider;
    private BigDecimal amount;
    private BigDecimal cashReceived;
    private BigDecimal changeAmount;
}
