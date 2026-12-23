package ph.com.tteh.enums.product;

import java.math.BigDecimal;

public record DailyStockValues(
        BigDecimal opening,
        BigDecimal added,
        BigDecimal wastage,
        BigDecimal restockQty,
        BigDecimal closing,
        Boolean finalized,
        String remarks
) {}