package ph.com.tteh.dto.product;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ProductCategoryResponse {

    private Long id;
    private String categoryCode;
    private String categoryName;
    private String description;
    private Boolean active;
    private Long linkedItemsCount;
}
