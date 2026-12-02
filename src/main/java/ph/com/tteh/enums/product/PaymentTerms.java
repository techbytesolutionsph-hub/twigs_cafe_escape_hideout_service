package ph.com.tteh.enums.product;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PaymentTerms {

    CASH("Full payment upon purchase"),
    COD("Cash on Delivery"),
    NET_7("Payment within 7 days"),
    NET_15("Payment within 15 days"),
    NET_30("Payment within 30 days"),
    NET_45("Payment within 45 days"),
    NET_60("Payment within 60 days"),
    PREPAID("Payment required before delivery");

    private final String value;
}