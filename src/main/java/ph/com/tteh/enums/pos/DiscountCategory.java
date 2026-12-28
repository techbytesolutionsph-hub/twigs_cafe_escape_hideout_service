package ph.com.tteh.enums.pos;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum DiscountCategory {
    STATUTORY_DISCOUNT_20("20% Statutory Discount"),
    BN_PC_5("5% Basic Necessities / Prime Commodities");

    private final String value;
}
