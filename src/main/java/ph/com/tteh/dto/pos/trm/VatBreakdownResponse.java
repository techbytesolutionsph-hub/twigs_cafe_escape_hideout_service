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
public class VatBreakdownResponse {

    private Long id;
    private BigDecimal vatableGross;
    private BigDecimal vatableSales;
    private BigDecimal vatAmount;
    private BigDecimal vatExemptSales;
    private BigDecimal zeroRatedSales;
    private BigDecimal totalDiscount;
}
