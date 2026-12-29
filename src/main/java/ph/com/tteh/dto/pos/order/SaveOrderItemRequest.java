package ph.com.tteh.dto.pos.order;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class SaveOrderItemRequest {

    private Long productId;
    private String variantName;
    private Integer quantity;
}
