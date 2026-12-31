package ph.com.tteh.entity.pos;

import jakarta.persistence.*;
import lombok.*;
import ph.com.tteh.entity.common.AuditableEntity;
import ph.com.tteh.enums.pos.PaymentMethod;
import ph.com.tteh.enums.pos.TransactionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(
        name = "tteh_app_pos_trm_transaction",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_pos_transaction_invoice",
                        columnNames = "invoice_number"
                )
        },
        indexes = {
                @Index(name = "idx_pos_transaction_date", columnList = "transaction_date")
        }
)
@NoArgsConstructor
@AllArgsConstructor
public class AppPosTransaction extends AuditableEntity {

    @Column(name = "invoice_number", nullable = false, unique = true, length = 50)
    private String invoiceNumber;

    @Column(name = "branch_name")
    private String branchName;

    @Column(name = "branch_address")
    private String branchAddress;

    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "cashier_fullname")
    private String cashierFullName;

    @Column(name = "transaction_date", nullable = false)
    private LocalDateTime transactionDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", length = 30)
    private PaymentMethod paymentMethod;

    @OneToOne(mappedBy = "transaction", cascade = CascadeType.ALL, orphanRemoval = true)
    private AppPosDeviceDetails deviceDetails;

    @OneToMany(mappedBy = "transaction", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AppPosTransactionItem> items = new ArrayList<>();

    @OneToMany(mappedBy = "transaction", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AppPosTransactionDiscount> discounts = new ArrayList<>();

    @OneToMany(mappedBy = "transaction", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AppPosTransactionPayment> payments = new ArrayList<>();

    @OneToMany(mappedBy = "transaction", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AppPosTransactionReturn> returns = new ArrayList<>();

    @Column(name = "subtotal", precision = 15, scale = 2, nullable = false)
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Column(name = "discount", precision = 15, scale = 2)
    private BigDecimal discount = BigDecimal.ZERO;

    @Column(name = "withholding_tax", precision = 15, scale = 2)
    private BigDecimal withholdingTax = BigDecimal.ZERO;

    @OneToOne(mappedBy = "transaction", cascade = CascadeType.ALL, orphanRemoval = true)
    private AppPosTransactionVatBreakdown vatBreakdown;

    @Column(name = "total", precision = 15, scale = 2, nullable = false)
    private BigDecimal total = BigDecimal.ZERO;

    @Column(name = "cash_received", precision = 15, scale = 2)
    private BigDecimal cashReceived = BigDecimal.ZERO;

    @Column(name = "change_amount", precision = 15, scale = 2)
    private BigDecimal change = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private TransactionStatus status = TransactionStatus.COMPLETED;

    public void setDeviceDetails(AppPosDeviceDetails deviceDetails) {
        this.deviceDetails = deviceDetails;

        if (deviceDetails != null) {
            deviceDetails.setTransaction(this);
        }
    }

    public void addItem(AppPosTransactionItem item) {
        items.add(item);
        item.setTransaction(this);
    }

    public void addDiscount(AppPosTransactionDiscount discount) {
        discounts.add(discount);
        discount.setTransaction(this);
    }

    public void addPayment(AppPosTransactionPayment payment) {
        payments.add(payment);
        payment.setTransaction(this);
    }

    public void setVatBreakdown(AppPosTransactionVatBreakdown breakdown) {
        this.vatBreakdown = breakdown;

        if (breakdown != null) {
            breakdown.setTransaction(this);
        }
    }
}
