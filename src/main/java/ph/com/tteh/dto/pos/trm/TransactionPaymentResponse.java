package ph.com.tteh.dto.pos.trm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionPaymentResponse {

    private Long paymentId;
    private String paymentMethod;
    private String paymentProvider;
    private BigDecimal amount;
    private BigDecimal cashReceived;
    private BigDecimal changeAmount;
}
