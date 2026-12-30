package ph.com.tteh.dto.pos.order;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AppPosOrderItemResponse {

    private Long id;
    private String name;
    private String variantName;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal total;
    private Long productId;
    private Long productVariantId;
}
