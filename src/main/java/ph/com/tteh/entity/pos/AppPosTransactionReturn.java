package ph.com.tteh.entity.pos;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import ph.com.tteh.entity.common.BaseEntity;

@Getter
@Setter
@Entity
@Table(name = "tteh_app_pos_trm_transaction_return")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppPosTransactionReturn extends BaseEntity {

    @Column(name = "refund_method", length = 30, nullable = false)
    private String refundMethod;

    @Column(name = "reason", columnDefinition = "TEXT", nullable = false)
    private String reason;

    @Column(name = "refundable_amount", precision = 12, scale = 2, nullable = false)
    private BigDecimal refundableAmount;

    @Column(name = "return_status", length = 30, nullable = false)
    private String returnStatus;

    @CreationTimestamp
    @Column(name = "returned_at", nullable = false, updatable = false)
    private LocalDateTime returnedAt;

    @OneToMany(mappedBy = "transactionReturn", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<AppPosTransactionReturnItem> items = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "transaction_id", nullable = false)
    private AppPosTransaction transaction;
}
