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
import ph.com.tteh.service.util.IdGeneratorUtils;
import ph.com.tteh.service.util.logging.LoggingService;
import ph.com.tteh.service.util.pos.AppPosOrderMapper;

@Service
@RequiredArgsConstructor
public class PosOrderService {

    private final AppPosOrderRepository orderPosRepository;
    private final AppProductRepository productRepository;
    private final AppProductVariantRepository productVariantRepository;
    private final ProductInventoryService productInventoryService;
    private final LoggingService loggingService;
    private final AppPosOrderMapper orderMapper;
    private final IdGeneratorUtils idGeneratorUtils;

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

        savedOrder.setOrderNo(idGeneratorUtils.generateOrderNumber(savedOrder.getId()));

        return orderMapper.toResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public List<AppPosOrderResponse> getOrders(String branchCode, String status) {

        List<AppPosOrder> orders;

        if (status == null || status.equalsIgnoreCase("ALL")) {
            orders = orderPosRepository.findByBranch_BranchCodeOrderByCreatedAtDesc(branchCode);
        } else {
            OrderStatus orderStatus = OrderStatus.valueOf(status.toUpperCase());
            orders = orderPosRepository.findByBranch_BranchCodeAndStatusOrderByCreatedAtDesc(
                            branchCode, orderStatus);
        }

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
                .createdAt(order.getCreatedAt())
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

    @Transactional
    public AppPosOrderResponse updateOrder(String uuid, Long orderId, SaveOrderRequest request)
            throws ServiceException {

        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new ServiceException(
                    HttpStatus.BAD_REQUEST.value(),
                    "Please add items to the order."
            );
        }

        AppPosOrder order = this.getOrderByIdAndBranchCode(uuid, orderId, request.getBranchCode());

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new ServiceException(HttpStatus.BAD_REQUEST.value(), "Only pending orders can be updated.");
        }

        order.setCustomerName(request.getCustomerName());
        order.setCustomerContact(request.getCustomerContact());
        order.setTableNumber(request.getTableNumber());
        order.setOrderRemarks(request.getOrderRemarks());

        order.getItems().clear();

        BigDecimal subtotal = BigDecimal.ZERO;

        for (SaveOrderItemRequest itemRequest : request.getItems()) {

            if (itemRequest.getQuantity() == null || itemRequest.getQuantity() <= 0) {
                throw new ServiceException(HttpStatus.BAD_REQUEST.value(), "Item quantity must be greater than zero.");
            }

            AppProduct product = productRepository
                    .findById(itemRequest.getProductId())
                    .orElseThrow(() ->
                            new ServiceException(HttpStatus.BAD_REQUEST.value(), "Product not found: " + itemRequest.getProductId())
                    );

            AppProductVariant variant = null;
            BigDecimal unitPrice = product.getSellingPrice();
            String variantName = "";

            if (itemRequest.getVariantName() != null && !itemRequest.getVariantName().isBlank()) {

                variantName = itemRequest.getVariantName().trim();

                variant = productVariantRepository
                        .findByProduct_IdAndVariantNameIgnoreCase(
                                product.getId(),
                                variantName
                        )
                        .orElseThrow(() ->
                                new ServiceException(
                                        HttpStatus.BAD_REQUEST.value(),
                                        "Product variant not found."
                                )
                        );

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

        /* Keep the original order ID and order number. */
        AppPosOrder updatedOrder = orderPosRepository.save(order);

        return orderMapper.toResponse(updatedOrder);
    }

    @Transactional
    public AppPosOrderResponse cancelOrder(String uuid, Long orderId, String branchCode) throws ServiceException {

        AppPosOrder order = this.getOrderByIdAndBranchCode(uuid, orderId, branchCode);

        if (order.getStatus() == OrderStatus.CANCELLED) {
            loggingService.error(uuid, getClass().getName(), "Order is already cancelled." + orderId, HttpStatus.BAD_REQUEST.value());
            throw new ServiceException(HttpStatus.BAD_REQUEST.value(), "Order is already cancelled.");
        }

        if (order.getStatus() != OrderStatus.PENDING) {
            loggingService.error(uuid, getClass().getName(), "Only pending orders can be cancelled." + orderId, HttpStatus.BAD_REQUEST.value());
            throw new ServiceException(HttpStatus.BAD_REQUEST.value(), "Only pending orders can be cancelled.");
        }

        order.setStatus(OrderStatus.CANCELLED);
        AppPosOrder cancelledOrder = orderPosRepository.save(order);

        loggingService.info(uuid, getClass().getName(),"","Order cancelled successfully. Order ID: " + orderId);

        return orderMapper.toResponse(cancelledOrder);
    }

    public AppPosOrder getOrderByIdAndBranchCode(String uuid, Long orderId, String branchCode) throws ServiceException {
        return orderPosRepository
                .findByIdAndBranch_BranchCode(orderId, branchCode)
                .orElseThrow(() -> {
                    loggingService.error(uuid, getClass().getName(), "Order not found with order ID: " + orderId, HttpStatus.NOT_FOUND.value());
                    return new ServiceException(HttpStatus.NOT_FOUND.value(), "Order not found.");
                });
    }

}