package ph.com.tteh.enums.product;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum StockAdjustmentReason {

    SUPPLIER_DELIVERY("Supplier Delivery"),
    IN_HOUSE_PRODUCTION("In-house Production"),
    BRANCH_TRANSFER_IN("Branch Transfer In"),
    STOCK_RETURN("Stock Return"),
    MANUAL_CORRECTION("Manual Stock Correction"),

    /* WASTAGE */
    EXPIRED("Expired"),
    SPOILED("Spoiled"),
    DAMAGED("Damaged"),
    PREPARATION_ERROR("Preparation Error"),

    /* GENERAL */
    OTHER("Other");

    private final String value;
}
