package ph.com.tteh.dto.pos.trm;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class VatBreakdownRequest {

    private BigDecimal vatableGross;
    private BigDecimal vatableSales;
    private BigDecimal vatAmount;
    private BigDecimal vatExemptSales;
    private BigDecimal zeroRatedSales;
    private BigDecimal totalDiscount;
}
