//package ph.com.tteh.entity.product;
//
//import jakarta.persistence.*;
//import lombok.*;
//import ph.com.tteh.entity.common.AuditableEntity;
//
//import java.math.BigDecimal;
//import java.time.LocalDate;
//
//@Getter
//@Setter
//@Entity
//@Table(name = "tteh_app_pos_inventory_batch")
//@NoArgsConstructor
//@AllArgsConstructor
//public class AppInventoryBatch extends AuditableEntity {
//
//    @Column(name = "quantity_received", precision = 12, scale = 3)
//    private BigDecimal quantityReceived = BigDecimal.ZERO;
//
//    @Column(name = "quantity_remaining", precision = 12, scale = 3)
//    private BigDecimal quantityRemaining = BigDecimal.ZERO;
//
//    @Column(name = "unit_cost", precision = 12, scale = 2)
//    private BigDecimal unitCost = BigDecimal.ZERO;
//
//    @Column(name = "expiration_date")
//    private LocalDate expirationDate;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "inventory_item_id")
//    private AppInventoryItem inventoryItem;
//}
