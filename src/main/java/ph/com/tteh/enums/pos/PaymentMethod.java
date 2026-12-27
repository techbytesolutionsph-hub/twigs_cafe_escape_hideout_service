package ph.com.tteh.enums.pos;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PaymentMethod {
    CASH("Cash"),
    BANK_TRANSFER("Bank Transfer"),
    GCASH("GCash"),
    MAYA("Maya"),
    CREDIT_CARD("Credit Card"),
    DEBIT_CARD("Debit Card"),
    OTHER("Other");

    private final String value;
}