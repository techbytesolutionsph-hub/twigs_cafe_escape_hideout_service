package ph.com.tteh.service.api.pos;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ph.com.tteh.dto.pos.CategoryResponse;
import ph.com.tteh.dto.pos.ProductResponse;
import ph.com.tteh.dto.pos.ProductVariantResponse;
import ph.com.tteh.dto.pos.trm.*;
import ph.com.tteh.entity.pos.*;
import ph.com.tteh.entity.product.AppInventoryItem;
import ph.com.tteh.entity.product.AppProduct;
import ph.com.tteh.entity.user.AppBranch;
import ph.com.tteh.enums.pos.TransactionStatus;
import ph.com.tteh.enums.product.ItemStatus;
import ph.com.tteh.exception.ServiceException;
import ph.com.tteh.repository.pos.AppPosTransactionRepository;
import ph.com.tteh.repository.product.AppInventoryItemRepository;
import ph.com.tteh.repository.product.AppProductCategoryRepository;
import ph.com.tteh.repository.product.AppProductRepository;
import ph.com.tteh.service.api.product.InventoryItemService;
import ph.com.tteh.service.api.product.ProductInventoryService;
import ph.com.tteh.utils.ObjectUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@Service
public class PointOfSaleTerminalService {

    private final AppPosTransactionRepository appPosTransactionRepository;
    private final AppProductRepository appProductRepository;
    private final AppProductCategoryRepository appProductCategoryRepository;
    private final AppInventoryItemRepository appInventoryItemRepository;
    private final ProductInventoryService productInventoryService;
    private final InventoryItemService inventoryItemService;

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
                            .icon(getCategoryIcon(categoryName))
                            .build());
                });

        return responses;
    }


    @Transactional(rollbackFor = Exception.class)
    public TransactionDataResponse createTransaction(String uuid, TransactionRequest request) throws ServiceException {

        AppBranch branch = productInventoryService.getBranchByCode(uuid, request.getBranchCode());

        AppPosTransaction transaction = new AppPosTransaction();
        transaction.setBranch(branch);
        transaction.setCustomerId(request.getCustomerId());
        transaction.setTransactionDate(request.getTransactionDate());
        transaction.setPaymentMethod(request.getPaymentMethod());

        transaction.setDeviceDetails(ObjectUtils.copyAs(request.getDeviceDetails(), AppPosDeviceDetails.class));

        /*
         * TRANSACTION ITEMS
         */
        for (TransactionItemRequest requestItem : request.getItems()) {

            AppPosTransactionItem item = new AppPosTransactionItem();
            item.setProductId(requestItem.getProductId());
            item.setName(requestItem.getName());
            item.setVariantName(requestItem.getVariantName());
            item.setQuantity(requestItem.getQuantity());
            item.setUnitPrice(requestItem.getUnitPrice());
            item.setTaxType(requestItem.getTaxType());

            BigDecimal grossAmount = requestItem.getQuantity().multiply(requestItem.getUnitPrice());
            item.setGrossAmount(grossAmount);
            item.setDiscountAmount(BigDecimal.ZERO);
            item.setNetAmount(grossAmount);

            transaction.addItem(item);
        }

        /*
         * TRANSACTION DISCOUNTS
         */
        for (TransactionDiscountRequest discount : request.getDiscounts()) {

            AppPosTransactionDiscount txnDiscount = new AppPosTransactionDiscount();
            txnDiscount.setDiscountType(discount.getDiscountType());
            txnDiscount.setValueType(discount.getValueType());
            txnDiscount.setDiscountValue(discount.getDiscountValue());
            txnDiscount.setDiscountAmount(discount.getDiscountAmount());
            txnDiscount.setAppliesTo(discount.getAppliesTo());
            txnDiscount.setDiscountCategory(discount.getDiscountCategory());

            txnDiscount.setCustomerName(discount.getCustomerName());
            txnDiscount.setCustomerIdNumber(discount.getCustomerIdNumber());
            txnDiscount.setCustomerAddress(discount.getCustomerAddress());
            txnDiscount.setCustomerTin(discount.getCustomerTin());
            txnDiscount.setChildBirthDate(discount.getChildBirthDate());

            txnDiscount.setVerifiedAnnualIncome(discount.getVerifiedAnnualIncome());
            txnDiscount.setBnpcWeeklyPurchases(discount.getBnpcWeeklyPurchases());
            txnDiscount.setBnpcFourKindsVerified(discount.getBnpcFourKindsVerified());

            /*
             * DISCOUNT ITEMS
             */
            for (TransactionDiscountItemRequest di : discount.getItems()) {

                AppPosTransactionDiscountItem discountItem = new AppPosTransactionDiscountItem();
                discountItem.setProductId(di.getProductId());
                discountItem.setDiscountAmount(di.getDiscountAmount());
                txnDiscount.addItem(discountItem);

                /*
                 * Allocate discount to corresponding transaction item.
                 */
                AppPosTransactionItem transactionItem = transaction.getItems()
                        .stream()
                        .filter(item ->
                                item.getProductId().equals(di.getProductId())
                        )
                        .findFirst()
                        .orElseThrow(() ->
                                new IllegalArgumentException("Discount item does not exist in transaction: " + di.getProductId())
                        );

                BigDecimal currentDiscount = transactionItem.getDiscountAmount();
                transactionItem.setDiscountAmount(currentDiscount.add(di.getDiscountAmount()));
                transactionItem.setNetAmount(transactionItem.getGrossAmount().subtract(transactionItem.getDiscountAmount()));
            }

            transaction.addDiscount(txnDiscount);
        }

        /*
         * TRANSACTION PAYMENTS
         */
        for (TransactionPaymentRequest payment : request.getPayments()) {

            AppPosTransactionPayment txnPayment = new AppPosTransactionPayment();
            txnPayment.setPaymentMethod(payment.getPaymentMethod());
            txnPayment.setPaymentProvider(payment.getPaymentProvider());
            txnPayment.setAmount(payment.getAmount());
            txnPayment.setCashReceived(payment.getCashReceived());
            txnPayment.setChangeAmount(payment.getChangeAmount());

            transaction.addPayment(txnPayment);
        }

        /*
         * TRANSACTION TOTALS
         */
        transaction.setSubtotal(request.getSubtotal());
        transaction.setDiscount(request.getDiscount());
        transaction.setWithholdingTax(request.getWithholdingTax());

        transaction.setVatBreakdown(ObjectUtils.copyAs(request.getVatBreakdown(), AppPosTransactionVatBreakdown.class));

        transaction.setTotal(request.getTotal());
        transaction.setCashReceived(request.getCashReceived());
        transaction.setChange(request.getChange());

        transaction.setStatus(TransactionStatus.COMPLETED);

        /*
         * DEDUCT INVENTORY
         */
        for (TransactionItemRequest item : request.getItems()) {
            AppProduct product = productInventoryService.findProductByProductId(uuid, item.getProductId());
            AppInventoryItem inventoryItem = productInventoryService.findInventoryItemBySku(uuid, product.getSku());

            inventoryItemService.deductInventoryStock(uuid, inventoryItem, item.getQuantity(), product.getProductUnit());
        }

        /*
         * SAVE TRANSACTION
         */
        appPosTransactionRepository.save(transaction);

        return TransactionDataResponse.builder()
                .build();
    }

    private String getCategoryIcon(String categoryName) {
        String category = categoryName.toLowerCase().trim();

        if (category.contains("cake") || category.contains("dessert")) {
            return "fa-cake-candles";
        }

        if (category.contains("drink") || category.contains("beverage")) {
            return "fa-glass-water";
        }

        if (category.contains("cookie")) {
            return "fa-cookie-bite";
        }

        if (category.contains("signature")) {
            return "fa-martini-glass-citrus";
        }

        if (category.contains("non-coffee") || category.contains("non coffee")) {
            return "fa-glass-water";
        }

        if (category.contains("classic beverage")) {
            return "fa-mug-hot";
        }

        if (category.contains("flavored coffee")) {
            return "fa-mug-saucer";
        }

        if (category.contains("coffee")) {
            return "fa-mug-saucer";
        }

        if (category.contains("muffin")) {
            return "fa-bread-slice";
        }

        if (category.contains("specialties") || category.contains("specialty")) {
            return "fa-star";
        }

        if (category.contains("appetizer") || category.contains("starter")) {
            return "fa-bowl-food";
        }

        if (category.contains("pasta") || category.contains("noodle")) {
            return "fa-utensils";
        }

        if (category.contains("burger")) {
            return "fa-burger";
        }

        if (category.contains("salad")) {
            return "fa-leaf";
        }

        if (category.contains("cheesecake")) {
            return "fa-cheese";
        }

        if (category.contains("bar")) {
            return "fa-grip-lines";
        }

        if (category.contains("tea")) {
            return "fa-mug-hot";
        }

        return "fa-tags";
    }
}
