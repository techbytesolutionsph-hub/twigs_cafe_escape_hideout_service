package ph.com.tteh.controller.frontend.settings;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import ph.com.tteh.dto.settings.AppBranchResponse;
import ph.com.tteh.exception.ServiceException;
import ph.com.tteh.service.api.front.PortalFrontService;
import ph.com.tteh.service.util.uuid.GenerateUUIDService;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/app/portal")
public class SettingsViewController {

    private final PortalFrontService portalFrontService;
    private final GenerateUUIDService generateUUIDService;

    @GetMapping(value = "/general-settings")
    public String generalSettingsPage(Model model) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        this.setupPage(model, "settings", "General Settings",
                "Configure system preferences, business details, and application settings.");

        List<AppBranchResponse> branches = portalFrontService.getShopBranches(uuid);
        model.addAttribute("branches", branches);

        return "pages/portal/settings/general/index";
    }

    private void setupPage(Model model, String nav, String pageTitle, String pageSubTitle) {
        model.addAttribute("nav", nav);
        model.addAttribute("pageTitle", pageTitle);
        model.addAttribute("pageSubTitle", pageSubTitle);
    }
}
