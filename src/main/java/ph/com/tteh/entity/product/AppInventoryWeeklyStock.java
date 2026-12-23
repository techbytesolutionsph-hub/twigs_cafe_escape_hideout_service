
package ph.com.tteh.entity.product;

import jakarta.persistence.*;
import lombok.*;
import ph.com.tteh.entity.common.AuditableEntity;
import ph.com.tteh.enums.product.InventoryUnit;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(
        name = "tteh_app_pos_inventory_weekly_stock",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_inventory_item_weekly_stock",
                        columnNames = {"inventory_item_id", "week_start_date"}
                )
        }
)
@NoArgsConstructor
@AllArgsConstructor
public class AppInventoryWeeklyStock extends AuditableEntity {

    @Column(name = "week_start_date", nullable = false)
    private LocalDate weekStartDate;

    @Column(name = "week_end_date", nullable = false)
    private LocalDate weekEndDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "inventory_unit")
    private InventoryUnit inventoryUnit;

    /* MONDAY */
    @Column(name = "date_monday")
    private LocalDate dateMonday;

    @Column(name = "opening_monday", precision = 12, scale = 3)
    private BigDecimal openingMonday = BigDecimal.ZERO;

    @Column(name = "added_monday", precision = 12, scale = 3)
    private BigDecimal addedMonday = BigDecimal.ZERO;

    @Column(name = "wastage_monday", precision = 12, scale = 3)
    private BigDecimal wastageMonday = BigDecimal.ZERO;

//    @Column(name = "used_monday", precision = 12, scale = 3)
//    private BigDecimal usedMonday = BigDecimal.ZERO;

    @Column(name = "restock_quantity_monday", precision = 12, scale = 3)
    private BigDecimal restockQuantityMonday = BigDecimal.ZERO;

    @Column(name = "closing_monday", precision = 12, scale = 3)
    private BigDecimal closingMonday = BigDecimal.ZERO;

    @Column(name = "finalized_monday")
    private Boolean finalizedMonday = false;

    @Column(name = "remarks_monday", length = 500)
    private String remarksMonday;

    /* TUESDAY */
    @Column(name = "date_tuesday")
    private LocalDate dateTuesday;

    @Column(name = "opening_tuesday", precision = 12, scale = 3)
    private BigDecimal openingTuesday = BigDecimal.ZERO;

    @Column(name = "added_tuesday", precision = 12, scale = 3)
    private BigDecimal addedTuesday = BigDecimal.ZERO;

    @Column(name = "wastage_tuesday", precision = 12, scale = 3)
    private BigDecimal wastageTuesday = BigDecimal.ZERO;

//    @Column(name = "used_tuesday", precision = 12, scale = 3)
//    private BigDecimal usedTuesday = BigDecimal.ZERO;

    @Column(name = "restock_quantity_tuesday", precision = 12, scale = 3)
    private BigDecimal restockQuantityTuesday = BigDecimal.ZERO;

    @Column(name = "closing_tuesday", precision = 12, scale = 3)
    private BigDecimal closingTuesday = BigDecimal.ZERO;

    @Column(name = "finalized_tuesday")
    private Boolean finalizedTuesday = false;

    @Column(name = "remarks_tuesday", length = 500)
    private String remarksTuesday;

    /* WEDNESDAY */
    @Column(name = "date_wednesday")
    private LocalDate dateWednesday;

    @Column(name = "opening_wednesday", precision = 12, scale = 3)
    private BigDecimal openingWednesday = BigDecimal.ZERO;

    @Column(name = "added_wednesday", precision = 12, scale = 3)
    private BigDecimal addedWednesday = BigDecimal.ZERO;

    @Column(name = "wastage_wednesday", precision = 12, scale = 3)
    private BigDecimal wastageWednesday = BigDecimal.ZERO;

//    @Column(name = "used_wednesday", precision = 12, scale = 3)
//    private BigDecimal usedWednesday = BigDecimal.ZERO;

    @Column(name = "restock_quantity_wednesday", precision = 12, scale = 3)
    private BigDecimal restockQuantityWednesday = BigDecimal.ZERO;

    @Column(name = "closing_wednesday", precision = 12, scale = 3)
    private BigDecimal closingWednesday = BigDecimal.ZERO;

    @Column(name = "finalized_wednesday")
    private Boolean finalizedWednesday = false;

    @Column(name = "remarks_wednesday", length = 500)
    private String remarksWednesday;

    /* THURSDAY */
    @Column(name = "date_thursday")
    private LocalDate dateThursday;

    @Column(name = "opening_thursday", precision = 12, scale = 3)
    private BigDecimal openingThursday = BigDecimal.ZERO;

    @Column(name = "added_thursday", precision = 12, scale = 3)
    private BigDecimal addedThursday = BigDecimal.ZERO;

    @Column(name = "wastage_thursday", precision = 12, scale = 3)
    private BigDecimal wastageThursday = BigDecimal.ZERO;

//    @Column(name = "used_thursday", precision = 12, scale = 3)
//    private BigDecimal usedThursday = BigDecimal.ZERO;

    @Column(name = "restock_quantity_thursday", precision = 12, scale = 3)
    private BigDecimal restockQuantityThursday = BigDecimal.ZERO;

    @Column(name = "closing_thursday", precision = 12, scale = 3)
    private BigDecimal closingThursday = BigDecimal.ZERO;

    @Column(name = "finalized_thursday")
    private Boolean finalizedThursday = false;

    @Column(name = "remarks_thursday", length = 500)
    private String remarksThursday;

    /* FRIDAY */
    @Column(name = "date_friday")
    private LocalDate dateFriday;

    @Column(name = "opening_friday", precision = 12, scale = 3)
    private BigDecimal openingFriday = BigDecimal.ZERO;

    @Column(name = "added_friday", precision = 12, scale = 3)
    private BigDecimal addedFriday = BigDecimal.ZERO;

    @Column(name = "wastage_friday", precision = 12, scale = 3)
    private BigDecimal wastageFriday = BigDecimal.ZERO;

//    @Column(name = "used_friday", precision = 12, scale = 3)
//    private BigDecimal usedFriday = BigDecimal.ZERO;

    @Column(name = "restock_quantity_friday", precision = 12, scale = 3)
    private BigDecimal restockQuantityFriday = BigDecimal.ZERO;

    @Column(name = "closing_friday", precision = 12, scale = 3)
    private BigDecimal closingFriday = BigDecimal.ZERO;

    @Column(name = "finalized_friday")
    private Boolean finalizedFriday = false;

    @Column(name = "remarks_friday", length = 500)
    private String remarksFriday;

    /* SATURDAY */
    @Column(name = "date_saturday")
    private LocalDate dateSaturday;

    @Column(name = "opening_saturday", precision = 12, scale = 3)
    private BigDecimal openingSaturday = BigDecimal.ZERO;

    @Column(name = "added_saturday", precision = 12, scale = 3)
    private BigDecimal addedSaturday = BigDecimal.ZERO;

    @Column(name = "wastage_saturday", precision = 12, scale = 3)
    private BigDecimal wastageSaturday = BigDecimal.ZERO;

//    @Column(name = "used_saturday", precision = 12, scale = 3)
//    private BigDecimal usedSaturday = BigDecimal.ZERO;

    @Column(name = "restock_quantity_saturday", precision = 12, scale = 3)
    private BigDecimal restockQuantitySaturday = BigDecimal.ZERO;

    @Column(name = "closing_saturday", precision = 12, scale = 3)
    private BigDecimal closingSaturday = BigDecimal.ZERO;

    @Column(name = "finalized_saturday")
    private Boolean finalizedSaturday = false;

    @Column(name = "remarks_saturday", length = 500)
    private String remarksSaturday;

    /* SUNDAY */
    @Column(name = "date_sunday")
    private LocalDate dateSunday;

    @Column(name = "opening_sunday", precision = 12, scale = 3)
    private BigDecimal openingSunday = BigDecimal.ZERO;

    @Column(name = "added_sunday", precision = 12, scale = 3)
    private BigDecimal addedSunday = BigDecimal.ZERO;

    @Column(name = "wastage_sunday", precision = 12, scale = 3)
    private BigDecimal wastageSunday = BigDecimal.ZERO;

//    @Column(name = "used_sunday", precision = 12, scale = 3)
//    private BigDecimal usedSunday = BigDecimal.ZERO;

    @Column(name = "restock_quantity_sunday", precision = 12, scale = 3)
    private BigDecimal restockQuantitySunday = BigDecimal.ZERO;

    @Column(name = "closing_sunday", precision = 12, scale = 3)
    private BigDecimal closingSunday = BigDecimal.ZERO;

    @Column(name = "finalized_sunday")
    private Boolean finalizedSunday = false;

    @Column(name = "remarks_sunday", length = 500)
    private String remarksSunday;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inventory_item_id", nullable = false)
    private AppInventoryItem inventoryItem;
}