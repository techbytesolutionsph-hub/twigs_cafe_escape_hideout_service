package ph.com.tteh.dto.pos.order;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class SaveOrderRequest {

    private String branchCode;
    private String customerName;
    private String customerContact;
    private String tableNumber;
    private String orderRemarks;

    private List<SaveOrderItemRequest> items;
}
