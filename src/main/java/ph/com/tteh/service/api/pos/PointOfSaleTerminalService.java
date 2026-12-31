package ph.com.tteh.service.api.pos;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ph.com.tteh.dto.pos.CategoryResponse;
import ph.com.tteh.dto.pos.ProductResponse;
import ph.com.tteh.dto.pos.ProductVariantResponse;
import ph.com.tteh.dto.pos.trm.*;
import ph.com.tteh.entity.pos.*;
import ph.com.tteh.entity.product.AppProduct;
import ph.com.tteh.entity.user.AppBranch;
import ph.com.tteh.enums.pos.OrderStatus;
import ph.com.tteh.enums.pos.TransactionStatus;
import ph.com.tteh.enums.product.ItemStatus;
import ph.com.tteh.exception.ServiceException;
import ph.com.tteh.repository.pos.AppPosOrderRepository;
import ph.com.tteh.repository.pos.AppPosTransactionRepository;
import ph.com.tteh.repository.product.AppProductRepository;
import ph.com.tteh.service.api.product.ProductInventoryService;
import ph.com.tteh.service.util.IdGeneratorUtils;
import ph.com.tteh.service.util.logging.LoggingService;
import ph.com.tteh.service.util.pos.PointOfSaleTerminalHelper;
import ph.com.tteh.utils.ObjectUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@Service
public class PointOfSaleTerminalService {

    private final AppPosTransactionRepository appPosTransactionRepository;
    private final AppProductRepository appProductRepository;
    private final AppPosOrderRepository orderPosRepository;
    private final ProductInventoryService productInventoryService;
    private final PosOrderService posOrderService;
    private final IdGeneratorUtils idGeneratorUtils;
    private final LoggingService loggingService;

    public List<ProductResponse> getAllPOSProducts(String branchCode) {

        List<AppProduct> products = appProductRepository.findProductsByBranchAndStatus(
                branchCode,
                ItemStatus.ACTIVE
        );

        List<ProductResponse> responses = new ArrayList<>();
        products.forEach(product -> {
            responses.add(ProductResponse.builder()
                    .id(product.getId())
                    .name(product.getProductName())
                    .category(product.getCategory().getCategoryName())
                    .price(product.getSellingPrice())
                    .image(product.getProductLink())
                    .variants(product.getVariants().stream()
                            .filter(variant -> variant.getStatus() == ItemStatus.ACTIVE)
                            .map(variant -> ProductVariantResponse.builder()
                                    .name(variant.getVariantName())
                                    .price(variant.getSellingPrice())
                                    .build())
                            .toList())
                    .build());
        });

        return responses;
    }

    public List<CategoryResponse> getAllPOSCategories(String branchCode) {

        List<CategoryResponse> responses = new ArrayList<>();

        /* Add the default All category. */
        responses.add(CategoryResponse.builder()
                .name("All")
                .icon("fa-mug-hot")
                .build());

        appProductRepository.findActiveCategoriesWithProducts(branchCode)
                .forEach(category -> {
                    String categoryName = category.getCategoryName();
                    responses.add(CategoryResponse.builder()
                            .name(categoryName)
                            .icon(PointOfSaleTerminalHelper.getCategoryIcon(categoryName))
                            .build());
                });

        return responses;
    }

    @Transactional(rollbackFor = Exception.class)
    public TransactionDataResponse createTransaction(String uuid, TransactionRequest request) throws ServiceException {

        String invoiceNumber = idGeneratorUtils.invoiceNumberId();
        AppBranch branch = productInventoryService.getBranchByCode(uuid, request.getBranchCode());

        AppPosTransaction transaction = new AppPosTransaction();

        /* TRANSACTION DETAILS */
        transaction.setInvoiceNumber(invoiceNumber);
        transaction.setBranchName(branch.getBranchName());
        transaction.setBranchAddress(branch.getAddress());
        transaction.setCustomerId(request.getCustomerId());
        transaction.setCashierFullName(request.getCashierFullName());
        transaction.setTransactionDate(request.getTransactionDate());
        transaction.setPaymentMethod(request.getPaymentMethod());
        transaction.setStatus(request.getStatus());

        /* Device Details */
        AppPosDeviceDetails deviceDetails = ObjectUtils.copyAs(
                request.getDeviceDetails(), AppPosDeviceDetails.class
        );

        if (deviceDetails != null) {
            deviceDetails.setTransaction(transaction);
            transaction.setDeviceDetails(deviceDetails);
        }

        /* Transaction Items */
        List<AppPosTransactionItem> items = new ArrayList<>();

        for (TransactionItemRequest requestItem : request.getItems()) {
            AppPosTransactionItem item = ObjectUtils.copyAs(requestItem, AppPosTransactionItem.class);

            item.setTransaction(transaction);
            items.add(item);
        }

        transaction.setItems(items);

        /* Transaction Discounts */
        List<AppPosTransactionDiscount> discounts = new ArrayList<>();

        for (TransactionDiscountRequest discount : request.getDiscounts()) {
            AppPosTransactionDiscount txnDiscount = ObjectUtils.copyAs(
                    discount, AppPosTransactionDiscount.class
            );

            txnDiscount.setTransaction(transaction);

            List<AppPosTransactionDiscountItem> discountItems = new ArrayList<>();

            for (TransactionDiscountItemRequest di : discount.getItems()) {
                AppPosTransactionDiscountItem discountItem = ObjectUtils.copyAs(
                        di, AppPosTransactionDiscountItem.class
                );

                discountItem.setDiscount(txnDiscount);
                discountItems.add(discountItem);
            }

            txnDiscount.setItems(discountItems);
            discounts.add(txnDiscount);
        }

        transaction.setDiscounts(discounts);

        /* Transaction Payments */
        List<AppPosTransactionPayment> payments = new ArrayList<>();

        for (TransactionPaymentRequest payment : request.getPayments()) {
            AppPosTransactionPayment txnPayment = ObjectUtils.copyAs(
                    payment, AppPosTransactionPayment.class
            );

            txnPayment.setTransaction(transaction);
            payments.add(txnPayment);
        }

        transaction.setPayments(payments);

        /* Transaction Amounts */
        transaction.setSubtotal(request.getSubtotal());
        transaction.setDiscount(request.getDiscount());
        transaction.setWithholdingTax(request.getWithholdingTax());

        /* VAT Breakdown */
        AppPosTransactionVatBreakdown vatBreakdown = ObjectUtils.copyAs(
                request.getVatBreakdown(), AppPosTransactionVatBreakdown.class
        );

        transaction.setVatBreakdown(vatBreakdown);

        /* Payment Summary */
        transaction.setTotal(request.getTotal());
        transaction.setCashReceived(request.getCashReceived());
        transaction.setChange(request.getChange());

        /* Save Transaction */
        appPosTransactionRepository.save(transaction);

        /* Update order status */
        if (request.getOrderId() != null) {
            AppPosOrder order = posOrderService.getOrderByIdAndBranchCode(uuid, request.getOrderId(), request.getBranchCode());
            order.setStatus(OrderStatus.COMPLETED);

            orderPosRepository.save(order);
        }

        return ObjectUtils.copyAs(transaction, TransactionDataResponse.class);
    }

    @Transactional(readOnly = true)
    public List<TransactionDataResponse> getSuccessfulTransactions(LocalDate startDate, LocalDate endDate) {

        ZoneId zoneId = ZoneId.of("Asia/Manila");

        LocalDate resolvedStartDate = startDate != null
                ? startDate
                : LocalDate.now(zoneId);

        LocalDate resolvedEndDate = endDate != null
                ? endDate
                : LocalDate.now(zoneId);

        LocalDateTime startDateTime = resolvedStartDate.atStartOfDay();
        LocalDateTime endDateTime = resolvedEndDate.plusDays(1).atStartOfDay();

        List<AppPosTransaction> transactions = appPosTransactionRepository
                .findTransactionsByDateRange(TransactionStatus.COMPLETED, startDateTime, endDateTime);

        return transactions.stream()
                .map(this::mapTransactionResponse)
                .toList();
    }

    private TransactionDataResponse mapTransactionResponse(
            AppPosTransaction transaction) {

        return TransactionDataResponse.builder()
                .id(transaction.getId())
                .invoiceNumber(transaction.getInvoiceNumber())
                .branchName(transaction.getBranchName())
                .branchAddress(transaction.getBranchAddress())
                .customerId(transaction.getCustomerId())
                .cashierFullName(transaction.getCashierFullName())
                .transactionDate(transaction.getTransactionDate())
                .paymentMethod(transaction.getPaymentMethod())

                .items(transaction.getItems() == null
                        ? new ArrayList<>()
                        : transaction.getItems().stream()
                        .map(item -> TransactionItemResponse.builder()
                                .productId(item.getProductId())
                                .name(item.getName())
                                .variantName(item.getVariantName())
                                .quantity(item.getQuantity())
                                .unitPrice(item.getUnitPrice())
                                .taxType(item.getTaxType())
                                .grossAmount(item.getGrossAmount())
                                .discountAmount(item.getDiscountAmount())
                                .netAmount(item.getNetAmount())
                                .build())
                        .toList())

                .discounts(transaction.getDiscounts() == null
                        ? new ArrayList<>()
                        : transaction.getDiscounts().stream()
                        .map(discount ->
                                TransactionDiscountResponse.builder()
                                        .id(discount.getId())
                                        .discountType(discount.getDiscountType())
                                        .valueType(discount.getValueType())
                                        .discountValue(discount.getDiscountValue())
                                        .discountAmount(discount.getDiscountAmount())
                                        .appliesTo(discount.getAppliesTo())
                                        .discountCategory(discount.getDiscountCategory())
                                        .customerName(discount.getCustomerName())
                                        .customerIdNumber(discount.getCustomerIdNumber())
                                        .customerAddress(discount.getCustomerAddress())
                                        .customerTin(discount.getCustomerTin())
                                        .childBirthDate(discount.getChildBirthDate())
                                        .verifiedAnnualIncome(discount.getVerifiedAnnualIncome())
                                        .bnpcWeeklyPurchases(discount.getBnpcWeeklyPurchases())
                                        .bnpcFourKindsVerified(discount.getBnpcFourKindsVerified())

                                        .items(discount.getItems() == null
                                                ? new ArrayList<>()
                                                : discount.getItems().stream()
                                                .map(item ->
                                                        TransactionDiscountItemResponse.builder()
                                                                .id(item.getId())
                                                                .productId(item.getProductId())
                                                                .discountAmount(item.getDiscountAmount())
                                                                .build())
                                                .toList())

                                        .build())
                        .toList())

                .payments(transaction.getPayments() == null
                        ? new ArrayList<>()
                        : transaction.getPayments().stream()
                        .map(payment ->
                                TransactionPaymentResponse.builder()
                                        .id(payment.getId())
                                        .paymentMethod(payment.getPaymentMethod())
                                        .paymentProvider(payment.getPaymentProvider())
                                        .amount(payment.getAmount())
                                        .cashReceived(payment.getCashReceived())
                                        .changeAmount(payment.getChangeAmount())
                                        .referenceNumber(payment.getReferenceNumber())
                                        .build())
                        .toList())

                .subtotal(transaction.getSubtotal())
                .discount(transaction.getDiscount())
                .withholdingTax(transaction.getWithholdingTax())

                .vatBreakdown(transaction.getVatBreakdown() == null
                        ? null
                        : VatBreakdownResponse.builder()
                        .id(transaction.getVatBreakdown().getId())
                        .vatableGross(transaction.getVatBreakdown().getVatableGross())
                        .vatableSales(transaction.getVatBreakdown().getVatableSales())
                        .vatAmount(transaction.getVatBreakdown().getVatAmount())
                        .vatExemptSales(transaction.getVatBreakdown().getVatExemptSales())
                        .zeroRatedSales(transaction.getVatBreakdown().getZeroRatedSales())
                        .totalDiscount(transaction.getVatBreakdown().getTotalDiscount())
                        .build())

                .total(transaction.getTotal())
                .cashReceived(transaction.getCashReceived())
                .change(transaction.getChange())
                .status(transaction.getStatus())
                .createdAt(transaction.getCreatedAt())
                .createdBy(transaction.getCreatedBy())
                .build();
    }

}
