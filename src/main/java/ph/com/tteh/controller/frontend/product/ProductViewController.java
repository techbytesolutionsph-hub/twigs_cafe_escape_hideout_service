package ph.com.tteh.controller.frontend.product;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ph.com.tteh.dto.product.AppSupplierResponse;
import ph.com.tteh.dto.product.InventoryItemResponse;
import ph.com.tteh.dto.product.ProductCategoryResponse;
import ph.com.tteh.dto.product.ProductResponse;
import ph.com.tteh.dto.settings.AppBranchResponse;
import ph.com.tteh.exception.ServiceException;
import ph.com.tteh.service.api.front.PortalFrontService;
import ph.com.tteh.service.util.logging.LoggingService;
import ph.com.tteh.service.util.uuid.GenerateUUIDService;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/app/portal")
public class ProductViewController {

    private final PortalFrontService portalFrontService;
    private final GenerateUUIDService generateUUIDService;
    private final LoggingService loggingService;

    @GetMapping(value = "/products")
    public String productDashboardPage(Model model) {
        this.setupPage(model, "products", "Products Dashboard",
                "Manage products, categories, pricing, and product availability.");

        List<ProductResponse> products = portalFrontService.getAllProducts();
        model.addAttribute("products", products);

        return "pages/portal/products/product/index";
    }

    @GetMapping(value = "/products/add-product")
    public String addProductPage(Model model) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        this.setupPage(model, "products", "New Product",
                "Add and configure products in your catalog.");

        List<ProductCategoryResponse> categories = portalFrontService.getAllProductCategories();
        model.addAttribute("categories", categories);

        List<AppBranchResponse> branches = portalFrontService.getShopBranches(uuid);
        model.addAttribute("branches", branches);

        List<InventoryItemResponse> items = portalFrontService.getAllInventoryItems();
        model.addAttribute("items",  items);

        return "pages/portal/products/product/add/index";
    }

    @GetMapping(value = "/products/edit-product")
    public String editProductPage(Model model, @RequestParam("sku") String sku) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        this.setupPage(model, "products", "Edit Product",
                "Update and configure products in your catalog.");

        loggingService.info(uuid, this.getClass().getName(), "", "Product SKU : " + sku);

        List<ProductCategoryResponse> categories = portalFrontService.getAllProductCategories();
        model.addAttribute("categories", categories);

        List<AppBranchResponse> branches = portalFrontService.getShopBranches(uuid);
        model.addAttribute("branches", branches);

        List<InventoryItemResponse> items = portalFrontService.getAllInventoryItems();
        model.addAttribute("items",  items);

        ProductResponse product = portalFrontService.getProductBySKU(uuid, sku);
        model.addAttribute("product", product);

        return "pages/portal/products/product/edit/index";
    }

    @GetMapping(value = "/categories")
    public String categoryPage(Model model) {
        this.setupPage(model, "products", "Product Categories",
                "Manage categories for your café products.");

        List<ProductCategoryResponse> categories = portalFrontService.getAllProductCategories();
        model.addAttribute("categories", categories);

        return "pages/portal/products/category/index";
    }

    @GetMapping(value = "/inventory-stock")
    public String inventoryAndStockPage(Model model) {
        this.setupPage(model, "products", "Inventory / Stock",
                "Monitor and manage your current inventory across all branches.");

        List<InventoryItemResponse> items = portalFrontService.getAllInventoryItems();
        model.addAttribute("items",  items);

        return "pages/portal/products/inventory/index";
    }

    @GetMapping(value = "/inventory-stock/add-inventory-item")
    public String addItemPage(Model model) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        this.setupPage(model, "inventory", "New Inventory Item",
                "Add and configure ingredients, supplies, and stock items for your branches.");

        List<ProductCategoryResponse> categories = portalFrontService.getAllProductCategories();
        model.addAttribute("categories", categories);

        List<AppBranchResponse> branches = portalFrontService.getShopBranches(uuid);
        model.addAttribute("branches", branches);

        List<AppSupplierResponse> suppliers = portalFrontService.getAllProductSuppliers();
        model.addAttribute("suppliers", suppliers);

        return "pages/portal/products/inventory/add/index";
    }

    @GetMapping(value = "/suppliers")
    public String suppliersPage(Model model) {
        this.setupPage(model, "products", "Product/Item Suppliers",
                "Manage suppliers and their associated products and inventory items.");

        List<AppSupplierResponse> suppliers = portalFrontService.getAllProductSuppliers();
        model.addAttribute("suppliers", suppliers);

        return "pages/portal/products/supplier/index";
    }

    private void setupPage(Model model, String nav, String pageTitle, String pageSubTitle) {
        model.addAttribute("nav", nav);
        model.addAttribute("pageTitle", pageTitle);
        model.addAttribute("pageSubTitle", pageSubTitle);
    }
}
