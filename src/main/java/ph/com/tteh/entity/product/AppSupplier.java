package ph.com.tteh.entity.product;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ph.com.tteh.entity.common.AuditableEntity;
import ph.com.tteh.enums.product.PaymentTerms;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "tteh_app_pos_product_supplier")
@NoArgsConstructor
@AllArgsConstructor
public class AppSupplier extends AuditableEntity {

    @Column(name = "supplier_code", nullable = false, unique = true)
    private String supplierCode;

    @Column(name = "supplier_name", nullable = false)
    private String supplierName;

    @Column(name = "contact_person")
    private String contactPerson;

    @Column(name = "email")
    private String email;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "address", length = 500)
    private String address;

    @Column(name = "tin")
    private String tin;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_terms", nullable = false)
    private PaymentTerms paymentTerms;

    @Column(name = "notes", length = 1000)
    private String notes;

    @Column(name = "is_active", nullable = false)
    private Boolean active = true;

    @OneToMany(mappedBy = "preferredSupplier", fetch = FetchType.LAZY)
    private List<AppInventoryItem> inventoryItems = new ArrayList<>();

    @OneToMany(mappedBy = "preferredSupplier", fetch = FetchType.LAZY)
    private List<AppProduct> products = new ArrayList<>();
}
