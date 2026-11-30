package ph.com.tteh.controller.frontend.product;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
@RequestMapping("/app/portal")
public class ProductViewController {

    @GetMapping(value = "/products")
    public String productDashboardPage(Model model) {
        this.setupPage(model, "products", "Products Dashboard",
                "Manage products, categories, pricing, and product availability.");

        return "pages/portal/products/product/index";
    }

    @GetMapping(value = "/products/add-product")
    public String addProductPage(Model model) {
        this.setupPage(model, "products", "New Product",
                "Add and configure products in your catalog.");

        return "pages/portal/products/product/add/index";
    }

    @GetMapping(value = "/categories")
    public String categoryPage(Model model) {
        this.setupPage(model, "products", "Product Categories",
                "Manage categories for your café products.");

        return "pages/portal/products/category/index";
    }

    @GetMapping(value = "/inventory-stock")
    public String inventoryAndStockPage(Model model) {
        this.setupPage(model, "products", "Inventory / Stock",
                "Monitor and manage your current inventory across all branches.");

        return "pages/portal/products/inventory/index";
    }

    @GetMapping(value = "/inventory-stock/add-inventory-item")
    public String addItemPage(Model model) {
        this.setupPage(model, "inventory", "New Inventory Item",
                "Add and configure ingredients, supplies, and stock items for your branches.");

        return "pages/portal/products/inventory/add/index";
    }

    private void setupPage(Model model, String nav, String pageTitle, String pageSubTitle) {
        model.addAttribute("nav", nav);
        model.addAttribute("pageTitle", pageTitle);
        model.addAttribute("pageSubTitle", pageSubTitle);
    }
}
