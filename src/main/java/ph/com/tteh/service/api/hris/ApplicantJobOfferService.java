package ph.com.tteh.service.api.hris;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ph.com.tteh.dto.hris.ApplicantOfferCallRequest;
import ph.com.tteh.dto.hris.ApplicantOfferRequest;
import ph.com.tteh.dto.hris.ApplicantOfferResponse;
import ph.com.tteh.dto.response.CommonResponse;
import ph.com.tteh.entity.hris.management.AppApplicant;
import ph.com.tteh.entity.hris.management.AppApplicantOffer;
import ph.com.tteh.entity.hris.management.AppApplicantOfferCall;
import ph.com.tteh.entity.staff.generalinfo.AppEmployeeProfile;
import ph.com.tteh.enums.OfferStatus;
import ph.com.tteh.exception.ServiceException;
import ph.com.tteh.repository.hris.AppApplicantOfferRepository;
import ph.com.tteh.service.api.management.EmploymentRegistryService;
import ph.com.tteh.service.db.SequenceGeneratorService;
import ph.com.tteh.service.util.IdGeneratorUtils;
import ph.com.tteh.service.util.logging.LoggingService;
import ph.com.tteh.utils.LocalDateUtils;
import ph.com.tteh.utils.ObjectUtils;

import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional
public class ApplicantJobOfferService {

    private final AppApplicantOfferRepository appApplicantOfferRepository;
    private final EmploymentRegistryService employmentRegistryService;
    private final ApplicantInterviewService applicantInterviewService;
    private final SequenceGeneratorService sequenceGeneratorService;
    private final IdGeneratorUtils idGeneratorUtils;
    private final LoggingService loggingService;

    public CommonResponse createJobOffer(String uuid, ApplicantOfferRequest request) throws ServiceException {

        loggingService.info(uuid, this.getClass().getName(), "", "Applicant ID: " + request.getApplicantId());
        AppApplicant applicant = applicantInterviewService.findAppApplicantById(uuid, request.getApplicantId());

        loggingService.info(uuid, this.getClass().getName(), "", "Hiring Manager ID: " + request.getHiringManagerId());
        AppEmployeeProfile hiringManager = employmentRegistryService.getAppEmployeeProfile(uuid, request.getHiringManagerId());

        String dateOffered = String.valueOf(LocalDate.now().getYear());
        long nextJobOfferSeq = sequenceGeneratorService.getJobOrderIdNextSequence();
        String jobOrderNo =  idGeneratorUtils.generateJobOrderId(dateOffered, nextJobOfferSeq);

        AppApplicantOffer offer = new AppApplicantOffer();
        offer.setJobOrderNo(jobOrderNo);
        offer.setApplicant(applicant);
        offer.setPositionTitle(request.getPositionTitle());
        offer.setEmploymentType(request.getEmploymentType());
        offer.setProposedSalary(request.getProposedSalary());
        offer.setHiringManager(hiringManager);
        offer.setSalaryPeriod(request.getSalaryPeriod());
        offer.setProposedStartDate(request.getProposedStartDate());
        offer.setExpirationDate(request.getExpirationDate());
        offer.setOfferDate(request.getProposedStartDate());
        offer.setWorkLocation(request.getWorkLocation());
        offer.setOfferNotes(request.getOfferNotes());
        offer.setSentAt(LocalDateUtils.getLocalDateTime());

        offer.setOfferStatus(OfferStatus.DRAFT);

        offer.setOfferFileName(request.getOfferFileName());
        offer.setOfferLetterUrl(request.getOfferLetterUrl());
        offer.setOfferLetterPublicId(request.getOfferLetterPublicId());

        AppApplicantOffer saved = appApplicantOfferRepository.save(offer);

        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("offer", saved);

        return CommonResponse.builder()
                .returnCode(HttpStatus.CREATED.value())
                .returnMessage("Applicant job offer created successfully!")
                .responseBody(responseBody)
                .build();
    }

    @Transactional
    public void updateJobOfferStatus(String uuid, ApplicantOfferRequest request) throws ServiceException {
        AppApplicantOffer offer = appApplicantOfferRepository.findByJobOrderNo(request.getJobOrderNo());

        if (offer == null) {
            loggingService.error(uuid, getClass().getName(),
                    "Applicant job offer not found for job offer no. : " + request.getJobOrderNo(),
                    HttpStatus.NOT_FOUND.value());

            throw new ServiceException(HttpStatus.NOT_FOUND.value(), "Applicant job offer not found!");
        }

        if (request.getOfferCalls() != null
                && !request.getOfferCalls().isEmpty()) {

            request.getOfferCalls().forEach(callRequest -> {

                offer.getOfferCalls().stream()
                        .filter(offerCall ->
                                offerCall.getId() != null && offerCall.getId().equals(callRequest.getId())
                        )
                        .findFirst()
                        .ifPresent(offerCall -> {
                            offerCall.setCallDate(callRequest.getCallDate());
                            offerCall.setCallTime(callRequest.getCallTime());
                            offerCall.setCallMethod(callRequest.getCallMethod());
                            offerCall.setCallStatus(callRequest.getCallStatus());
                            offerCall.setMeetingLink(callRequest.getMeetingLink());
                        });
            });
        }

        appApplicantOfferRepository.save(offer);
    }

    @Transactional
    public void updateJobOfferCallStatus(String uuid, ApplicantOfferRequest request) throws ServiceException {
        AppApplicantOffer offer = appApplicantOfferRepository.findByJobOrderNo(request.getJobOrderNo());

        if (offer == null) {
            loggingService.error(uuid, getClass().getName(),
                    "Applicant job offer not found for job offer no. : " + request.getJobOrderNo(),
                    HttpStatus.NOT_FOUND.value());

            throw new ServiceException(HttpStatus.NOT_FOUND.value(), "Applicant job offer not found!");
        }

        if (request.getOfferCalls() != null) {
            request.getOfferCalls().forEach(callRequest ->
                    offer.getOfferCalls().stream()
                            .filter(offerCall -> offerCall.getId().equals(callRequest.getId()))
                            .findFirst()
                            .ifPresent(offerCall ->
                                    offerCall.setCallStatus(callRequest.getCallStatus())
                            )
            );
        }

        offer.setOfferStatus(request.getOfferStatus());

        appApplicantOfferRepository.save(offer);
    }

    public CommonResponse scheduleJobOfferCall(String uuid, ApplicantOfferCallRequest request)
            throws ServiceException {

        AppApplicantOffer offer = appApplicantOfferRepository.findByJobOrderNo(request.getJobOrderNo());

        if (offer == null) {
            loggingService.error(uuid, getClass().getName(),
                    "Applicant job offer not found for job offer no. : " + request.getJobOrderNo(),
                    HttpStatus.NOT_FOUND.value());

            throw new ServiceException(HttpStatus.NOT_FOUND.value(), "Applicant job offer not found!");
        }

        AppApplicantOfferCall offerCall = new AppApplicantOfferCall();
        offerCall.setCallMethod(request.getCallMethod());
        offerCall.setCallStatus(request.getCallStatus());
        offerCall.setCallDate(request.getCallDate());
        offerCall.setCallTime(request.getCallTime());
        offerCall.setMeetingLink(request.getMeetingLink());

        offer.addOfferCall(offerCall);

        offer.setOfferStatus(OfferStatus.SENT);

        AppApplicantOffer saved = appApplicantOfferRepository.save(offer);

        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("offer", saved);

        return CommonResponse.builder()
                .returnCode(HttpStatus.CREATED.value())
                .returnMessage("Applicant job offer call created successfully!")
                .responseBody(responseBody)
                .build();
    }

    public List<ApplicantOfferResponse> getApplicantOffers(String uuid) throws ServiceException {
        List<AppApplicantOffer> offers = appApplicantOfferRepository.findAll(
                Sort.by(Sort.Order.desc("creationDate").nullsLast())
        );

        List<ApplicantOfferResponse> responses = new ArrayList<>();

        for(AppApplicantOffer offer : offers) {

            ApplicantOfferResponse response = ObjectUtils.copyAs(offer, ApplicantOfferResponse.class);

            response.setApplicantFullName(
                    offer.getApplicant().getFirstName() + " " +
                            offer.getApplicant().getMiddleName() + " " +
                            offer.getApplicant().getLastName() +
                            (offer.getApplicant().getSuffix() != null && !offer.getApplicant().getSuffix().isBlank()
                                    ? " " + offer.getApplicant().getSuffix()
                                    : "")
            );

            response.setHiringManagerFullName(
                    offer.getHiringManager().getFirstName() + " " +
                            offer.getHiringManager().getMiddleName() + " " +
                            offer.getHiringManager().getLastName() +
                            (offer.getHiringManager().getSuffix() != null && !offer.getHiringManager().getSuffix().isBlank()
                                    ? " " + offer.getHiringManager().getSuffix()
                                    : "")
            );

            response.setOfferCalls(
                    offer.getOfferCalls().stream()
                            .sorted(Comparator.comparing(
                                    AppApplicantOfferCall::getCallDate,
                                    Comparator.nullsLast(Comparator.reverseOrder())
                            ))
                            .map(call -> ObjectUtils.copyAs(
                                    call, ApplicantOfferResponse.ApplicantOfferCallResponse.class
                            ))
                            .toList()
            );

            responses.add(response);
        }
        return responses;
    }

    public void updateJobOfferNotes(String uuid,  ApplicantOfferRequest request) throws ServiceException {

        AppApplicantOffer offer = appApplicantOfferRepository.findByJobOrderNo(request.getJobOrderNo());

        if (offer == null) {
            loggingService.error(uuid, getClass().getName(),
                    "Applicant job offer not found for job offer no. : " + request.getJobOrderNo(),
                    HttpStatus.NOT_FOUND.value());

            throw new ServiceException(HttpStatus.NOT_FOUND.value(), "Applicant job offer not found!");
        }

        offer.setOfferNotes(request.getOfferNotes());

        appApplicantOfferRepository.save(offer);
    }

    public long findOffersCountByOfferStatus(OfferStatus status){
        return appApplicantOfferRepository.countByOfferStatus(status);
    }

    public long findAllOffersCountByOfferStatus(List<OfferStatus> statuses){
        return appApplicantOfferRepository.countByOfferStatusIn(statuses);
    }
}
