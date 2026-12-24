package ph.com.tteh.service.api.front;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ph.com.tteh.dto.admin.AppUserResponse;
import ph.com.tteh.dto.hris.ApplicantOfferResponse;
import ph.com.tteh.dto.hris.ApplicantResponse;
import ph.com.tteh.dto.product.*;
import ph.com.tteh.dto.response.DashboardCardResponse;
import ph.com.tteh.dto.response.DashboardMetricsResponse;
import ph.com.tteh.dto.settings.AppBranchResponse;
import ph.com.tteh.dto.staff.EmployeeResponse;
import ph.com.tteh.entity.staff.generalinfo.AppEmployeeProfile;
import ph.com.tteh.enums.OfferStatus;
import ph.com.tteh.enums.ScheduleStatus;
import ph.com.tteh.enums.hris.ApplicantStatus;
import ph.com.tteh.enums.product.ItemStatus;
import ph.com.tteh.exception.ServiceException;
import ph.com.tteh.service.api.admin.UserAccountService;
import ph.com.tteh.service.api.hris.ApplicantJobOfferService;
import ph.com.tteh.service.api.hris.RecruitmentService;
import ph.com.tteh.service.api.management.EmploymentRegistryService;
import ph.com.tteh.service.api.product.DailyInventoryService;
import ph.com.tteh.service.api.product.InventoryItemService;
import ph.com.tteh.service.api.product.ProductInventoryService;
import ph.com.tteh.service.api.settings.SettingsService;
import ph.com.tteh.utils.LocalDateUtils;
import ph.com.tteh.utils.ObjectUtils;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

@RequiredArgsConstructor
@Service
public class PortalFrontService {

    private final UserAccountService userAccountService;
    private final RecruitmentService recruitmentService;
    private final EmploymentRegistryService employmentRegistryService;
    private final ApplicantJobOfferService applicantJobOfferService;
    private final ProductInventoryService productInventoryService;
    private final InventoryItemService inventoryItemService;
    private final DailyInventoryService dailyInventoryService;
    private final SettingsService settingsService;

    public List<AppUserResponse> getAllUsers(){
        return userAccountService.getAllUsers();
    }

    public AppUserResponse findByUsername(String username) throws ServiceException {
        return userAccountService.findByUsername(username);
    }

    public List<ApplicantResponse> getAllApplicants() {
        return recruitmentService.getAllApplicants();
    }

    public ApplicantResponse getApplicant(Long applicantId) throws ServiceException {
        return ObjectUtils.copyAs(recruitmentService.getApplicant(applicantId), ApplicantResponse.class);
    }

    public List<ApplicantResponse> findByAppliedStage(ApplicantStatus stage) {
        return recruitmentService.findByAppliedStage(stage);
    }

    public List<EmployeeResponse> getEmployees() {
        return employmentRegistryService.getEmployees();
    }

    public List<ApplicantResponse> getAllAppliedAndScheduledApplicants() {
        return recruitmentService.getAllAppliedAndScheduledApplicants();
    }

    public AppEmployeeProfile getAppEmployeeProfile(String uuid, String employeeId) throws ServiceException {
        return employmentRegistryService.getAppEmployeeProfile(uuid, employeeId);
    }

    public List<ApplicantResponse> getAllJobOfferedApplicants() {
        return recruitmentService.getAllJobOfferedApplicants();
    }

    public List<ApplicantOfferResponse> getApplicantOffers(String uuid) throws ServiceException {
        return applicantJobOfferService.getApplicantOffers(uuid);
    }

    public List<AppBranchResponse> getShopBranches(String uuid) throws ServiceException {
        return settingsService.getShopBranches(uuid);
    }

    public List<ProductCategoryResponse> getAllProductCategories() {
        return productInventoryService.getAllProductCategories();
    }

    public List<AppSupplierResponse> getAllProductSuppliers() {
        return productInventoryService.getAllProductSuppliers();
    }

    public List<InventoryItemResponse> getAllInventoryItems() {
        return inventoryItemService.getAllInventoryItems();
    }

    public List<InventoryItemResponse> getAllActiveInventoryItems() {
        return inventoryItemService.getAllActiveInventoryItems();
    }

    public InventoryItemResponse getInventoryItemResponseBySku(String uuid, String sku) throws ServiceException {
        return inventoryItemService.getInventoryItemResponseBySku(uuid, sku);
    }

    public InventoryDailyStockResponse getInventoryDailyStock(String uuid, InventoryDailyStockRequest request) throws ServiceException {
        return dailyInventoryService.getInventoryDailyStock(uuid, request);
    }

    public List<InventoryStockAdjustmentItemResponse> getInventoryItemsForAdjustment(String branchCode) {
        return inventoryItemService.getInventoryItemsForAdjustment(branchCode);
    }

    public List<ProductResponse> getAllProducts() {
        return productInventoryService.getAllProducts();
    }

    public ProductResponse getProductBySKU(String uuid, String sku) throws ServiceException {
        return productInventoryService.getProductBySKU(uuid, sku);
    }

    public List<StockAdjustmentResponse> getAllStockAdjustments(){
        return inventoryItemService.getAllStockAdjustments();
    }

    public DashboardMetricsResponse candidateKPIs() {
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.withDayOfMonth(1);
        LocalDate endDate = today.withDayOfMonth(today.lengthOfMonth());

        int quarter = (LocalDate.now().getMonthValue() - 1) / 3 + 1;
        int currentQuarter = (today.getMonthValue() - 1) / 3;
        LocalDate startQuarterDate = LocalDate.of(today.getYear(), currentQuarter * 3 + 1, 1);
        LocalDate endQuarterDate = startDate.plusMonths(3).minusDays(1);


        long candidates = recruitmentService.getAllApplicants().size();
        long totalCandidatesCount = recruitmentService.countByAppliedDateBetween(startDate, endDate);
        DashboardCardResponse totalCandidates = DashboardCardResponse.builder()
                .value(String.valueOf(candidates))
                .message((totalCandidatesCount > 0 ? "+ " : "") + totalCandidatesCount + " this month")
                .build();

        long inInterview = recruitmentService.countAllByApplicantStatus(ApplicantStatus.INTERVIEW);
        long totalInInterviewCount = recruitmentService.countByApplicantStatusAndAppliedDateBetween(ApplicantStatus.INTERVIEW, startDate, endDate);
        DashboardCardResponse totalInInterviews = DashboardCardResponse.builder()
                .value(String.valueOf(inInterview))
                .message((totalInInterviewCount > 0 ? "+ " : "") + totalInInterviewCount + " this month")
                .build();

        long offered = recruitmentService.countAllByApplicantStatus(ApplicantStatus.OFFERED);
        long totalOfferedCount = recruitmentService.countByApplicantStatusAndAppliedDateBetween(ApplicantStatus.OFFERED, startDate, endDate);
        DashboardCardResponse totalOffered = DashboardCardResponse.builder()
                .value(String.valueOf(offered))
                .message((totalOfferedCount > 0 ? "+ " : "") + totalOfferedCount + " this month")
                .build();

        long hired = recruitmentService.countAllByApplicantStatus(ApplicantStatus.HIRED);
        long totalHiredCount = recruitmentService.countByApplicantStatusAndAppliedDateBetween(ApplicantStatus.HIRED, startQuarterDate, endQuarterDate);
        DashboardCardResponse totalHired = DashboardCardResponse.builder()
                .value(String.valueOf(hired))
                .message((totalHiredCount > 0 ? "+ " : "") + totalHiredCount + " vs Q" + quarter)
                .build();

        return DashboardMetricsResponse.builder()
                .totalCandidates(totalCandidates)
                .totalInInterviews(totalInInterviews)
                .totalOffered(totalOffered)
                .totalHiredThisQuarter(totalHired)
                .build();
    }

    public DashboardMetricsResponse applicantInterviewKPIs() {
        LocalDate today = LocalDateUtils.getLocalDateTime().toLocalDate();
        LocalDate thisWeekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate thisWeekEnd = thisWeekStart.plusWeeks(1);

        // Total applicants currently in the interview stage this week
        long totalInterviewThisWeekCount = recruitmentService.countByInterviewDateGreaterThanEqualAndInterviewDateLessThan(
                        thisWeekStart,
                        thisWeekEnd
                );

        // This week's scheduled interviews
        long thisWeekCount = recruitmentService.countByInterviewDateGreaterThanEqualAndInterviewDateLessThan(
                        thisWeekStart,
                        thisWeekEnd
                );

        // Last week's scheduled interviews
        LocalDate lastWeekStart = thisWeekStart.minusWeeks(1);

        long lastWeekCount = recruitmentService.countByInterviewDateGreaterThanEqualAndInterviewDateLessThan(
                        lastWeekStart,
                        thisWeekStart
                );

        long difference = thisWeekCount - lastWeekCount;

        DashboardCardResponse totalInterviewThisWeek = DashboardCardResponse.builder()
                .value(String.valueOf(totalInterviewThisWeekCount))
                .message((difference > 0 ? "+" : "") + difference + " vs last week")
                .build();

        // Today's scheduled interviews
        long totalInInterviewTodayCount = recruitmentService.countByInterviewDateGreaterThanEqualAndInterviewDateLessThan(
                        today,
                        today.plusDays(1)
                );

        // Today's interviews without results
        long totalInterviewRemainingCount = recruitmentService.totalInterviewsRemainingCount(today);
        DashboardCardResponse totalInInterviewToday = DashboardCardResponse.builder()
                .value(String.valueOf(totalInInterviewTodayCount))
                .message(totalInterviewRemainingCount + " interview"
                        + (totalInterviewRemainingCount == 1 ? "" : "s")
                        + " remaining")
                .build();

        // Total applicants offered
        long totalPassedApplicants =
                recruitmentService.countByAppliedStage(ApplicantStatus.OFFERED);

        DashboardCardResponse totalPassedInterviews = DashboardCardResponse.builder()
                .value(String.valueOf(totalPassedApplicants))
                .message("Across all candidates")
                .build();

        // Rescheduled interviews without results
        long totalInterviewRescheduledCount =
                recruitmentService.totalApplicantForReschedule(ScheduleStatus.RESCHEDULED);

        DashboardCardResponse totalInterviewRescheduled = DashboardCardResponse.builder()
                .value(String.valueOf(totalInterviewRescheduledCount))
                .message("Need new time slot")
                .build();

        return DashboardMetricsResponse.builder()
                .totalInterviewThisWeek(totalInterviewThisWeek)
                .totalInInterviewToday(totalInInterviewToday)
                .totalPassedInterviews(totalPassedInterviews)
                .totalInterviewRescheduled(totalInterviewRescheduled)
                .build();
    }

    public DashboardMetricsResponse employeeRegistryKPIs(){

        long employees = employmentRegistryService.getEmployeesCount();
        DashboardCardResponse totalEmployees = DashboardCardResponse.builder()
                .value(String.valueOf(employees))
                .message("All Employees")
                .build();

        long activeEmployees = employmentRegistryService.getActiveEmployeeCount();
        DashboardCardResponse totalActiveEmployees = DashboardCardResponse.builder()
                .value(String.valueOf(activeEmployees))
                .message("Currently Active")
                .build();

        long onLeaveEmployees = employmentRegistryService.getOnLeaveEmployeeCount();
        DashboardCardResponse totalOnLeaveEmployees = DashboardCardResponse.builder()
                .value(String.valueOf(onLeaveEmployees))
                .message("On Leave")
                .build();

        long resignedEmployees = employmentRegistryService.getResignedEmployeeCount();
        DashboardCardResponse totalResignedEmployees = DashboardCardResponse.builder()
                .value(String.valueOf(resignedEmployees))
                .message("Resigned Employees")
                .build();

        return DashboardMetricsResponse.builder()
                .totalEmployees(totalEmployees)
                .totalActiveEmployees(totalActiveEmployees)
                .totalOnLeaveEmployees(totalOnLeaveEmployees)
                .totalResignedEmployees(totalResignedEmployees)
                .build();
    }

    public DashboardMetricsResponse jobOfferKPIs() {

        long totalOffersCount = applicantJobOfferService.findAllOffersCountByOfferStatus(
                List.of(
                        OfferStatus.DRAFT,
                        OfferStatus.PENDING_APPROVAL,
                        OfferStatus.PENDING,
                        OfferStatus.SENT,
                        OfferStatus.ACCEPTED,
                        OfferStatus.DECLINED,
                        OfferStatus.EXPIRED,
                        OfferStatus.WITHDRAWN
                )
        );
        DashboardCardResponse totalOffers = DashboardCardResponse.builder()
                .value(String.valueOf(totalOffersCount))
                .message("All candidate offers")
                .build();

        long totalSentOffersCount = applicantJobOfferService.findOffersCountByOfferStatus(OfferStatus.SENT);
        DashboardCardResponse totalSentOffers = DashboardCardResponse.builder()
                .value(String.valueOf(totalSentOffersCount))
                .message("Awaiting candidates")
                .build();

        long totalAcceptedOffersCount = applicantJobOfferService.findOffersCountByOfferStatus(OfferStatus.ACCEPTED);
        DashboardCardResponse totalAcceptedOffers = DashboardCardResponse.builder()
                .value(String.valueOf(totalAcceptedOffersCount))
                .message("Ready for onboarding")
                .build();

        long totalRejectedOffersCount = applicantJobOfferService.findOffersCountByOfferStatus(OfferStatus.ACCEPTED);
        DashboardCardResponse totalRejectedOffers = DashboardCardResponse.builder()
                .value(String.valueOf(totalRejectedOffersCount))
                .message("Declined by candidates")
                .build();

        return DashboardMetricsResponse.builder()
                .totalOffers(totalOffers)
                .totalSentOffers(totalSentOffers)
                .totalAcceptedOffers(totalAcceptedOffers)
                .totalRejectedOffers(totalRejectedOffers)
                .build();
    }

    public DashboardMetricsResponse productsKPIs() {

        long totalProductsCount = productInventoryService.countAllProducts();
        DashboardCardResponse totalProducts = DashboardCardResponse.builder()
                .value(String.valueOf(totalProductsCount))
                .message("Active physical products")
                .build();

        long totalActiveProductsCount = productInventoryService.countAllProductsByStatus(ItemStatus.ACTIVE);
        DashboardCardResponse totalActiveProducts = DashboardCardResponse.builder()
                .value(String.valueOf(totalActiveProductsCount))
                .message("Available for sale")
                .build();

        long totalProductCategoriesCount = productInventoryService.countUniqueCategoryCodes();
        DashboardCardResponse totalProductCategories = DashboardCardResponse.builder()
                .value(String.valueOf(totalProductCategoriesCount))
                .message("Product categories")
                .build();

        long totalInactiveProductsCount = productInventoryService.countAllProductsByStatus(ItemStatus.INACTIVE);
        DashboardCardResponse totalInactiveProducts = DashboardCardResponse.builder()
                .value(String.valueOf(totalInactiveProductsCount))
                .message("Unavailable for sale")
                .build();

        return DashboardMetricsResponse.builder()
                .totalProducts(totalProducts)
                .totalActiveProducts(totalActiveProducts)
                .totalProductCategories(totalProductCategories)
                .totalInactiveProducts(totalInactiveProducts)
                .build();
    }
}
