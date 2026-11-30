package ph.com.tteh.entity.product;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ph.com.tteh.entity.common.AuditableEntity;

@Getter
@Setter
@Entity
@Table(name = "tteh_app_pos_product")
@NoArgsConstructor
@AllArgsConstructor
public class AppProduct extends AuditableEntity {

    @Column(name = "product_name")
    private String productName;
}
