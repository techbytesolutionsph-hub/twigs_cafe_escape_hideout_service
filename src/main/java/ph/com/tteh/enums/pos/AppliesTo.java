package ph.com.tteh.enums.pos;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AppliesTo {
    TOTAL_BILL("Total Bill"),
    PER_ITEM("Per Item"),
    TOTAL_BILL_20("Total Bill (20%)");

    private final String value;
}
