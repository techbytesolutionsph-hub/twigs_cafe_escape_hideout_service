package ph.com.tteh.controller.backend.settings;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ph.com.tteh.dto.response.CommonResponse;
import ph.com.tteh.dto.settings.AppBranchRequest;
import ph.com.tteh.exception.ServiceException;
import ph.com.tteh.service.api.settings.SettingsService;
import ph.com.tteh.service.util.logging.LoggingService;
import ph.com.tteh.service.util.uuid.GenerateUUIDService;

@RestController
@RequiredArgsConstructor
@Tag(name = "Settings Controller")
@RequestMapping("/api/v1/settings")
public class SettingsController {

    private final GenerateUUIDService generateUUIDService;
    private final LoggingService loggingService;
    private final SettingsService settingsService;

    @Operation(summary = "Create User Account")
    @PostMapping("/create-shop-branch")
    public ResponseEntity<CommonResponse> createUserAccount(@Valid @RequestBody AppBranchRequest request) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        loggingService.info(uuid, this.getClass().getName(), "", "AppBranchRequest : " + request.toString());
        return ResponseEntity.status(HttpStatus.CREATED).body(settingsService.createShopBranch(uuid, request));
    }
}
