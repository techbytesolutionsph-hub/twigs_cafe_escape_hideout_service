package ph.com.tteh.enums.product;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum StockAdjustmentType {
    ADD_STOCK("Add Stock"),
    WASTAGE("Wastage");

    private final String value;
}
