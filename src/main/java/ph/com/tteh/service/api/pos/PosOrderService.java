package ph.com.tteh.service.api.pos;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import ph.com.tteh.dto.pos.order.AppPosOrderItemResponse;
import ph.com.tteh.dto.pos.order.AppPosOrderResponse;
import ph.com.tteh.dto.pos.order.SaveOrderItemRequest;
import ph.com.tteh.dto.pos.order.SaveOrderRequest;
import ph.com.tteh.entity.pos.AppPosOrder;
import ph.com.tteh.entity.pos.AppPosOrderItem;
import ph.com.tteh.entity.product.AppProduct;
import ph.com.tteh.entity.product.AppProductVariant;
import ph.com.tteh.entity.user.AppBranch;
import ph.com.tteh.enums.pos.OrderStatus;
import ph.com.tteh.exception.ServiceException;
import ph.com.tteh.repository.pos.AppPosOrderRepository;
import ph.com.tteh.repository.pos.AppProductVariantRepository;
import ph.com.tteh.repository.product.AppProductRepository;
import ph.com.tteh.service.api.product.ProductInventoryService;
import ph.com.tteh.service.util.pos.AppPosOrderMapper;

@Service
@RequiredArgsConstructor
public class PosOrderService {

    private final AppPosOrderRepository orderPosRepository;
    private final AppProductRepository productRepository;
    private final AppProductVariantRepository productVariantRepository;
    private final ProductInventoryService productInventoryService;
    private final AppPosOrderMapper orderMapper;

    @Transactional
    public AppPosOrderResponse saveOrder(String uuid, SaveOrderRequest request) throws ServiceException {

        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new ServiceException(HttpStatus.BAD_REQUEST.value(), "Please add items to the order.");
        }

        AppBranch branch = productInventoryService.getBranchByCode(uuid, request.getBranchCode());

        AppPosOrder order = new AppPosOrder();
        order.setBranch(branch);
        order.setCustomerName(request.getCustomerName());
        order.setCustomerContact(request.getCustomerContact());
        order.setTableNumber(request.getTableNumber());
        order.setOrderRemarks(request.getOrderRemarks());
        order.setStatus(OrderStatus.PENDING);

        BigDecimal subtotal = BigDecimal.ZERO;

        for (SaveOrderItemRequest itemRequest : request.getItems()) {

            if (itemRequest.getQuantity() == null || itemRequest.getQuantity() <= 0) {
                throw new ServiceException(HttpStatus.BAD_REQUEST.value(), "Item quantity must be greater than zero.");
            }

            AppProduct product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new ServiceException(HttpStatus.BAD_REQUEST.value(),
                            "Product not found: " + itemRequest.getProductId()
                    ));

            AppProductVariant variant = null;
            BigDecimal unitPrice = product.getSellingPrice();
            String variantName = "";

            if (itemRequest.getVariantName() != null && !itemRequest.getVariantName().isBlank()) {

                variantName = itemRequest.getVariantName().trim();

                variant = productVariantRepository
                        .findByProduct_IdAndVariantNameIgnoreCase(product.getId(), variantName)
                        .orElseThrow(() -> new ServiceException(HttpStatus.BAD_REQUEST.value(), "Product variant not found."));

                unitPrice = variant.getSellingPrice();
            }

            BigDecimal itemTotal = unitPrice.multiply(
                    BigDecimal.valueOf(itemRequest.getQuantity())
            );

            AppPosOrderItem orderItem = new AppPosOrderItem();
            orderItem.setProduct(product);
            orderItem.setProductVariant(variant);
            orderItem.setName(product.getProductName());
            orderItem.setVariantName(variantName);
            orderItem.setQuantity(itemRequest.getQuantity());
            orderItem.setUnitPrice(unitPrice);
            orderItem.setTotal(itemTotal);

            order.addItem(orderItem);

            subtotal = subtotal.add(itemTotal);
        }

        order.setSubtotal(subtotal);
        order.setDiscount(BigDecimal.ZERO);
        order.setTotal(subtotal);

        AppPosOrder savedOrder = orderPosRepository.save(order);

        savedOrder.setOrderNo(savedOrder.getId());

        return orderMapper.toResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public List<AppPosOrderResponse> getOrders(String branchCode) {
        List<AppPosOrder> orders = orderPosRepository.findByBranch_BranchCodeAndStatusOrderByCreatedAtDesc(branchCode, OrderStatus.PENDING);
        return orderMapper.toResponseList(orders);
    }

    @Transactional(readOnly = true)
    public AppPosOrderResponse getOrderById(Long orderId, String branchCode)
            throws ServiceException {

        AppPosOrder order = orderPosRepository
                .findByIdAndBranch_BranchCode(orderId, branchCode)
                .orElseThrow(() ->
                        new ServiceException("Order not found.")
                );

        return AppPosOrderResponse.builder()
                .id(order.getId())
                .orderNo(order.getOrderNo())
                .branchId(order.getBranch().getBranchId())
                .customerName(order.getCustomerName())
                .customerContact(order.getCustomerContact())
                .tableNumber(order.getTableNumber())
                .subtotal(order.getSubtotal())
                .discount(order.getDiscount())
                .total(order.getTotal())
                .orderRemarks(order.getOrderRemarks())
                .status(order.getStatus())
                .items(order.getItems().stream()
                        .map(item -> AppPosOrderItemResponse.builder()
                                .id(item.getId())
                                .name(item.getProduct().getProductName())
                                .variantName(item.getVariantName())
                                .quantity(item.getQuantity())
                                .unitPrice(item.getUnitPrice())
                                .total(item.getTotal())
                                .productId(item.getProduct().getId())
                                .productVariantId(
                                        item.getProductVariant() != null
                                                ? item.getProductVariant().getId()
                                                : null
                                )
                                .build())
                        .toList())
                .build();
    }

}