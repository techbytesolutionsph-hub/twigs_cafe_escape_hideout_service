package ph.com.tteh.entity.pos;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ph.com.tteh.entity.common.BaseEntity;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "tteh_app_pos_trm_transaction_vat_breakdowns")
@NoArgsConstructor
@AllArgsConstructor
public class AppPosTransactionVatBreakdown extends BaseEntity {

    @Column(name = "vatable_gross", precision = 15, scale = 2)
    private BigDecimal vatableGross = BigDecimal.ZERO;

    @Column(name = "vatable_sales", precision = 15, scale = 2)
    private BigDecimal vatableSales = BigDecimal.ZERO;

    @Column(name = "vat_amount", precision = 15, scale = 2)
    private BigDecimal vatAmount = BigDecimal.ZERO;

    @Column(name = "vat_exempt_sales", precision = 15, scale = 2)
    private BigDecimal vatExemptSales = BigDecimal.ZERO;

    @Column(name = "zero_rated_sales", precision = 15, scale = 2)
    private BigDecimal zeroRatedSales = BigDecimal.ZERO;

    @Column(name = "total_discount", precision = 15, scale = 2)
    private BigDecimal totalDiscount = BigDecimal.ZERO;

    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_id", nullable = false, unique = true)
    private AppPosTransaction transaction;
}
