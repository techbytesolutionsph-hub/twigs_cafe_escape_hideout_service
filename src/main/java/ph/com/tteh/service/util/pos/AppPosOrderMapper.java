package ph.com.tteh.service.util.pos;

import org.springframework.stereotype.Component;
import ph.com.tteh.dto.pos.order.AppPosOrderItemResponse;
import ph.com.tteh.dto.pos.order.AppPosOrderResponse;
import ph.com.tteh.entity.pos.AppPosOrder;
import ph.com.tteh.entity.pos.AppPosOrderItem;

import java.util.Collections;
import java.util.List;

@Component
public final class AppPosOrderMapper {

    public AppPosOrderResponse toResponse(AppPosOrder order) {

        if (order == null) {
            return null;
        }

        AppPosOrderResponse response = new AppPosOrderResponse();

        response.setId(order.getId());
        response.setOrderNo(order.getOrderNo());

        if (order.getBranch() != null) {
            response.setBranchId(order.getBranch().getBranchId());
        }

        response.setCustomerName(order.getCustomerName());
        response.setCustomerContact(order.getCustomerContact());
        response.setTableNumber(order.getTableNumber());
        response.setSubtotal(order.getSubtotal());
        response.setDiscount(order.getDiscount());
        response.setTotal(order.getTotal());
        response.setOrderRemarks(order.getOrderRemarks());
        response.setStatus(order.getStatus());
        response.setCreatedAt(order.getCreatedAt());
        response.setItems(
                order.getItems() == null
                        ? Collections.emptyList()
                        : order.getItems().stream()
                        .map(this::toItemResponse)
                        .toList()
        );

        return response;
    }

    private AppPosOrderItemResponse toItemResponse(AppPosOrderItem item) {

        if (item == null) {
            return null;
        }

        AppPosOrderItemResponse response = new AppPosOrderItemResponse();

        response.setId(item.getId());
        response.setName(item.getName());
        response.setVariantName(item.getVariantName());
        response.setQuantity(item.getQuantity());
        response.setUnitPrice(item.getUnitPrice());
        response.setTotal(item.getTotal());

        if (item.getProduct() != null) {
            response.setProductId(item.getProduct().getId());
        }

        if (item.getProductVariant() != null) {
            response.setProductVariantId(item.getProductVariant().getId());
        }

        return response;
    }

    public List<AppPosOrderResponse> toResponseList(List<AppPosOrder> orders) {

        if (orders == null) {
            return Collections.emptyList();
        }

        return orders.stream()
                .map(this::toResponse)
                .toList();
    }
}
