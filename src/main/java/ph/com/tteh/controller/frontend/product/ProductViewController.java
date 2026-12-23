package ph.com.tteh.controller.frontend.product;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ph.com.tteh.dto.product.*;
import ph.com.tteh.dto.response.DashboardMetricsResponse;
import ph.com.tteh.dto.settings.AppBranchResponse;
import ph.com.tteh.exception.ServiceException;
import ph.com.tteh.service.api.front.PortalFrontService;
import ph.com.tteh.service.security.PortalUserDetails;
import ph.com.tteh.service.util.MethodBuilder;
import ph.com.tteh.service.util.logging.LoggingService;
import ph.com.tteh.service.util.uuid.GenerateUUIDService;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/app/portal")
public class ProductViewController {

    private final PortalFrontService portalFrontService;
    private final GenerateUUIDService generateUUIDService;
    private final LoggingService loggingService;

    @GetMapping(value = "/products")
    public String productDashboardPage(Model model, @AuthenticationPrincipal PortalUserDetails userDetails) {
        String uuid = generateUUIDService.generateUUID();
        this.setupPage(model, "products", "Products Dashboard",
                "Manage products, categories, pricing, and product availability.");

        String branchCode = userDetails.getBranchCode();
        loggingService.info(uuid, this.getClass().getName(), "", "Branch code : " + branchCode);

        List<ProductResponse> products = portalFrontService.getAllProducts();
        model.addAttribute("products", products);

        DashboardMetricsResponse kpi = portalFrontService.productsKPIs();
        model.addAttribute("kpi", kpi);

        return "pages/portal/products/product/index";
    }

    @GetMapping(value = "/products/add-product")
    public String addProductPage(Model model, @AuthenticationPrincipal PortalUserDetails userDetails) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        this.setupPage(model, "products", "Add Product",
                "Add and configure products in your catalog.");

        List<ProductCategoryResponse> categories = portalFrontService.getAllProductCategories();
        model.addAttribute("categories", categories);

        String branchCode = userDetails.getBranchCode();
        loggingService.info(uuid, this.getClass().getName(), "", "Branch code : " + branchCode);
        model.addAttribute("branchCode", branchCode);

        List<AppBranchResponse> branches = portalFrontService.getShopBranches(uuid);
        model.addAttribute("branches", branches);

        List<InventoryItemResponse> items = portalFrontService.getAllActiveInventoryItems();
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

    @GetMapping(value = "/inventory-stock")
    public String inventoryAndStockPage(Model model) {
        this.setupPage(model, "products", "Inventory / Stock",
                "Monitor and manage your current inventory across all branches.");

        List<InventoryItemResponse> items = portalFrontService.getAllInventoryItems();
        model.addAttribute("items",  items);

        return "pages/portal/products/inventory/index";
    }

    @GetMapping(value = "/inventory-stock/add-inventory-item")
    public String addItemPage(Model model, @AuthenticationPrincipal PortalUserDetails userDetails) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        this.setupPage(model, "inventory", "Add Inventory Item",
                "Add and configure ingredients, supplies, and stock items for your branches.");

        List<ProductCategoryResponse> categories = portalFrontService.getAllProductCategories();
        model.addAttribute("categories", categories);

        List<AppSupplierResponse> suppliers = portalFrontService.getAllProductSuppliers();
        model.addAttribute("suppliers", suppliers);

        String branchCode = userDetails.getBranchCode();
        loggingService.info(uuid, this.getClass().getName(), "", "Branch code : " + branchCode);
        model.addAttribute("branchCode", branchCode);

        List<AppBranchResponse> branches = portalFrontService.getShopBranches(uuid);
        model.addAttribute("branches", branches);

        return "pages/portal/products/inventory/add/index";
    }

    @GetMapping(value = "/inventory-stock/edit-inventory-item")
    public String editItemPage(Model model, @RequestParam("sku") String sku) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        this.setupPage(model, "inventory", "Edit Inventory Item",
                "Update inventory details, purchasing information, and stock settings for your branches.");

        InventoryItemResponse item = portalFrontService.getInventoryItemResponseBySku(uuid, sku);
        loggingService.info(uuid, this.getClass().getName(), "", "InventoryItemResponse : " + item);
        model.addAttribute("item", item);

        List<ProductCategoryResponse> categories = portalFrontService.getAllProductCategories();
        model.addAttribute("categories", categories);

        List<AppBranchResponse> branches = portalFrontService.getShopBranches(uuid);
        model.addAttribute("branches", branches);

        List<AppSupplierResponse> suppliers = portalFrontService.getAllProductSuppliers();
        loggingService.info(uuid, this.getClass().getName(), "", "List<AppSupplierResponse> suppliers : " + suppliers);
        model.addAttribute("suppliers", suppliers);

        return "pages/portal/products/inventory/edit/index";
    }

    @GetMapping(value = "/stock-adjustments")
    public String stockAdjustmentPage(Model model, @AuthenticationPrincipal PortalUserDetails userDetails) {
        this.setupPage(model, "products", "Stock Adjustments",
                "Record stocks addition and wastage adjustments.");

        model.addAttribute("adjustmentDate", LocalDate.now());
        String branchCode = userDetails.getBranchCode();

        List<InventoryStockAdjustmentItemResponse> items = portalFrontService.getInventoryItemsForAdjustment(branchCode);
        model.addAttribute("items",  items);

        return "pages/portal/products/stock-adjustment/index";
    }

    @GetMapping(value = "/inventory-form")
    public String inventoryFormPage(Model model, @AuthenticationPrincipal PortalUserDetails userDetails) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        this.setupPage(model, "products", "Daily Inventory Form",
                "Record opening stock, replenishments, wastage and closing count");

        List<InventoryItemResponse> items = portalFrontService.getAllInventoryItems();
        model.addAttribute("items",  items);

        String branchCode = userDetails.getBranchCode();
        InventoryDailyStockRequest request = MethodBuilder.buildInventoryDailyStockRequest(branchCode, userDetails.getHandlingAreas());
        InventoryDailyStockResponse inventories = portalFrontService.getInventoryDailyStock(uuid, request);
        loggingService.info(uuid, this.getClass().getName(), "", "Inventories : " + inventories.toString());
        loggingService.info(uuid, this.getClass().getName(), "", "branchCode : " + branchCode);
        model.addAttribute("inventories",  inventories);

        model.addAttribute("branchCode", branchCode);

        return "pages/portal/products/inventory-form/index";
    }

    @GetMapping(value = "/categories")
    public String categoryPage(Model model) {
        this.setupPage(model, "products", "Product Categories",
                "Manage categories for your café products.");

        List<ProductCategoryResponse> categories = portalFrontService.getAllProductCategories();
        model.addAttribute("categories", categories);

        return "pages/portal/products/category/index";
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
