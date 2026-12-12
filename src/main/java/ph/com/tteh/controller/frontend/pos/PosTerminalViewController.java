package ph.com.tteh.controller.frontend.pos;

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
public class PosTerminalViewController {

    private final PortalFrontService portalFrontService;
    private final GenerateUUIDService generateUUIDService;
    private final LoggingService loggingService;

    @GetMapping(value = "/pos-dashboard")
    public String posDashboardPage(Model model) {
        model.addAttribute("title",  "POS Dashboard | The Twigs");
        this.setupPage(model, "pos", "POS Dashboard",
                "Add and configure products in your catalog.");
        return "pages/portal/pos-landing-page/index";
    }

    @GetMapping(value = "/point-of-sale")
    public String pointOfSalePage(Model model) {
        model.addAttribute("title",  "Point of Sale | The Twigs");
        return "pages/portal/pos-landing-page/pos/index";
    }

    private void setupPage(Model model, String nav, String pageTitle, String pageSubTitle) {
        model.addAttribute("nav", nav);
        model.addAttribute("pageTitle", pageTitle);
        model.addAttribute("pageSubTitle", pageSubTitle);
    }
}
