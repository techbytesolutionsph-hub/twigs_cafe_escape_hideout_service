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
import ph.com.tteh.enums.product.ItemStatus;
import ph.com.tteh.exception.ServiceException;
import ph.com.tteh.repository.pos.AppPosDeviceDetailsRepository;
import ph.com.tteh.repository.pos.AppPosTransactionRepository;
import ph.com.tteh.repository.product.AppInventoryItemRepository;
import ph.com.tteh.repository.product.AppProductCategoryRepository;
import ph.com.tteh.repository.product.AppProductRepository;
import ph.com.tteh.service.api.product.InventoryItemService;
import ph.com.tteh.service.api.product.ProductInventoryService;
import ph.com.tteh.service.util.IdGeneratorUtils;
import ph.com.tteh.service.util.logging.LoggingService;
import ph.com.tteh.service.util.pos.PointOfSaleTerminalHelper;
import ph.com.tteh.utils.ObjectUtils;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@Service
public class PointOfSaleTerminalService {

    private final AppPosTransactionRepository appPosTransactionRepository;
    private final AppPosDeviceDetailsRepository appPosDeviceDetailsRepository;
    private final AppProductRepository appProductRepository;
    private final AppProductCategoryRepository appProductCategoryRepository;
    private final AppInventoryItemRepository appInventoryItemRepository;
    private final ProductInventoryService productInventoryService;
    private final InventoryItemService inventoryItemService;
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
            AppPosTransactionItem item = ObjectUtils.copyAs(
                    requestItem, AppPosTransactionItem.class
            );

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

        return ObjectUtils.copyAs(transaction, TransactionDataResponse.class);
    }

}
