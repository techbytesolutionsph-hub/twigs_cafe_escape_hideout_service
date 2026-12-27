package ph.com.tteh.service.api.pos;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ph.com.tteh.dto.pos.CategoryResponse;
import ph.com.tteh.dto.pos.ProductResponse;
import ph.com.tteh.dto.pos.ProductVariantResponse;
import ph.com.tteh.dto.pos.trm.TransactionDataResponse;
import ph.com.tteh.dto.pos.trm.TransactionRequest;
import ph.com.tteh.entity.product.AppProduct;
import ph.com.tteh.enums.product.ItemStatus;
import ph.com.tteh.exception.ServiceException;
import ph.com.tteh.repository.product.AppProductCategoryRepository;
import ph.com.tteh.repository.product.AppProductRepository;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@Service
public class PointOfSaleTerminalService {

    private final AppProductRepository appProductRepository;
    private final AppProductCategoryRepository appProductCategoryRepository;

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

    public TransactionDataResponse createTransaction(String uuid, TransactionRequest request) throws ServiceException {
        return TransactionDataResponse.builder().build();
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
