package ph.com.tteh.entity.product;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import ph.com.tteh.entity.common.BaseEntity;

@Getter
@Setter
@Entity
@Table(name = "tteh_app_pos_category")
@NoArgsConstructor
@AllArgsConstructor
public class AppCategory extends BaseEntity {

    @Column(name = "category_code")
    private String categoryCode;

    @Column(name = "category_name")
    private String categoryName;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "is_active")
    private Boolean active;
}
