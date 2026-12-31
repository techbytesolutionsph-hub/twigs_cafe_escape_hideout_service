package ph.com.tteh.dto.pos.order;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ph.com.tteh.enums.pos.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AppPosOrderResponse {

    private Long id;
    private String orderNo;
    private Long branchId;
    private String customerName;
    private String customerContact;
    private String tableNumber;
    private BigDecimal subtotal;
    private BigDecimal discount;
    private BigDecimal total;
    private String orderRemarks;
    private OrderStatus status;
    private LocalDateTime createdAt;

    private List<AppPosOrderItemResponse> items = new ArrayList<>();
}
