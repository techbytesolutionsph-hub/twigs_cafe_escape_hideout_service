package ph.com.tteh.service.api.settings;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import ph.com.tteh.dto.response.CommonResponse;
import ph.com.tteh.dto.settings.AppBranchRequest;
import ph.com.tteh.dto.settings.AppBranchResponse;
import ph.com.tteh.entity.user.AppBranch;
import ph.com.tteh.exception.ServiceException;
import ph.com.tteh.repository.settings.AppBranchRepository;
import ph.com.tteh.service.util.logging.LoggingService;
import ph.com.tteh.utils.ObjectUtils;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@Service
public class SettingsService {

    private final AppBranchRepository appBranchRepository;
    private final LoggingService loggingService;

    public CommonResponse createShopBranch(String uuid, AppBranchRequest request) throws ServiceException {

        if (appBranchRepository.existsByBranchCode(request.getBranchCode())) {
            loggingService.error(uuid, getClass().getName(), "Branch code already exists.", HttpStatus.CONFLICT.value());
            throw new ServiceException(HttpStatus.CONFLICT.value(), "Branch code already exists.");
        }

        AppBranch appBranch = ObjectUtils.copyAs(request, AppBranch.class);
        appBranch.setActive(Boolean.TRUE);
        appBranchRepository.save(appBranch);

        return CommonResponse.builder()
                .returnCode(HttpStatus.CREATED.value())
                .returnMessage("Shop branch created successfully!")
                .build();
    }

    public List<AppBranchResponse> getShopBranches(String uuid) throws ServiceException {
        List<AppBranchResponse> responses = new ArrayList<>();
        List<AppBranch> appBranches = appBranchRepository.findAll();
        for (AppBranch appBranch : appBranches) {
            responses.add(ObjectUtils.copyAs(appBranch, AppBranchResponse.class));
        }
        return responses;
    }
}
