package ph.com.tteh.enums.product;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum InventoryHandlingArea {
    KITCHEN("Kitchen"),
    BAR("Bar"),
    SERVICE_AREA("Service Area"),
    STORAGE("Storage"),
    OFFICE("Office"),;

    private final String description;
}
