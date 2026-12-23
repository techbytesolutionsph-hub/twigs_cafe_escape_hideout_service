package ph.com.tteh.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ph.com.tteh.enums.product.InventoryHandlingArea;

import java.util.Set;

@Getter
@AllArgsConstructor
public enum EmployeePosition {

    SUPER_ADMIN("Super Admin", Set.of(
            InventoryHandlingArea.KITCHEN,
            InventoryHandlingArea.BAR,
            InventoryHandlingArea.SERVICE_AREA,
            InventoryHandlingArea.STORAGE,
            InventoryHandlingArea.OFFICE
    )),

    IT_ADMINISTRATOR("IT Administrator", Set.of(
            InventoryHandlingArea.KITCHEN,
            InventoryHandlingArea.BAR,
            InventoryHandlingArea.SERVICE_AREA,
            InventoryHandlingArea.STORAGE,
            InventoryHandlingArea.OFFICE
    )),

    PARTNER("Business Partner", Set.of(
            InventoryHandlingArea.KITCHEN,
            InventoryHandlingArea.BAR,
            InventoryHandlingArea.SERVICE_AREA,
            InventoryHandlingArea.STORAGE,
            InventoryHandlingArea.OFFICE
    )),

    OPERATIONS_MANAGER("Operations Manager", Set.of(
            InventoryHandlingArea.KITCHEN,
            InventoryHandlingArea.BAR,
            InventoryHandlingArea.SERVICE_AREA,
            InventoryHandlingArea.STORAGE,
            InventoryHandlingArea.OFFICE
    )),

    HEAD_COOK("Head Cook", Set.of(
            InventoryHandlingArea.KITCHEN,
            InventoryHandlingArea.STORAGE
    )),

    KITCHEN_STAFF("Kitchen Staff", Set.of(
            InventoryHandlingArea.KITCHEN
    )),

    SERVICE_CREW("Service Crew", Set.of(
            InventoryHandlingArea.SERVICE_AREA
    )),

    BARISTA("Barista", Set.of(
            InventoryHandlingArea.BAR
    )),

    CASHIER("Cashier", Set.of(
            InventoryHandlingArea.SERVICE_AREA
    ));

    private final String displayPosition;
    private final Set<InventoryHandlingArea> handlingAreas;
}