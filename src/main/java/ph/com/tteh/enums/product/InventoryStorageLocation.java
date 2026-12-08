package ph.com.tteh.enums.product;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum InventoryStorageLocation {

    CHILLER("Chiller"),
    FREEZER("Freezer"),
    DRY_STORAGE("Dry Storage"),
    DISPLAY_AREA("Display Area"),
    BAR_AREA("Bar Area"),
    KITCHEN_AREA("Kitchen Area"),
    COUNTER_AREA("Counter Area"),
    OTHER("Other");

    private final String description;
}