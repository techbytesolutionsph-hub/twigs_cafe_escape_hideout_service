package ph.com.tteh.controller.backend.hris;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ph.com.tteh.dto.hris.ApplicantOfferCallRequest;
import ph.com.tteh.dto.hris.ApplicantOfferRequest;
import ph.com.tteh.dto.hris.ApplicantOfferResponse;
import ph.com.tteh.dto.response.CommonResponse;
import ph.com.tteh.exception.ServiceException;
import ph.com.tteh.service.api.hris.ApplicantJobOfferService;
import ph.com.tteh.service.util.logging.LoggingService;
import ph.com.tteh.service.util.uuid.GenerateUUIDService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Applicant Job Offer Controller")
@RequestMapping("/api/v1/offer")
public class ApplicantJobOfferController {

    private final ApplicantJobOfferService applicantJobOfferService;
    private final GenerateUUIDService generateUUIDService;
    private final LoggingService loggingService;

    @Operation(summary = "Create Job Offer")
    @PostMapping("/create-job-offer")
    public ResponseEntity<CommonResponse> createJobOffer(@Valid @RequestBody ApplicantOfferRequest request) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        loggingService.info(uuid, this.getClass().getName(), "", "AppApplicantOfferRequest : " + request.toString());
        return ResponseEntity.status(HttpStatus.CREATED).body(applicantJobOfferService.createJobOffer(uuid, request));
    }

    @Operation(summary = "Schedule Job Offer Call")
    @PostMapping("/schedule-job-offer-call")
    public ResponseEntity<CommonResponse> scheduleJobOfferCall(@Valid @RequestBody ApplicantOfferCallRequest request) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        loggingService.info(uuid, this.getClass().getName(), "", "ApplicantOfferCallRequest : " + request.toString());
        return ResponseEntity.status(HttpStatus.CREATED).body(applicantJobOfferService.scheduleJobOfferCall(uuid, request));
    }

    @Operation(summary = "Get Job Offers")
    @GetMapping("/get-job-offers")
    public ResponseEntity<List<ApplicantOfferResponse>> getApplicantOffers() throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        return ResponseEntity.ok(applicantJobOfferService.getApplicantOffers(uuid));
    }

    @Operation(summary = "Update Job Offer Status")
    @PutMapping("/update-job-offer-status")
    public ResponseEntity<Void> updateJobOfferStatus(@Valid @RequestBody ApplicantOfferRequest request) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        loggingService.info(uuid, this.getClass().getName(), "", "ApplicantOfferRequest : " + request.toString());
        applicantJobOfferService.updateJobOfferStatus(uuid, request);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Update Job Offer Call Status")
    @PutMapping("/update-job-offer-call-status")
    public ResponseEntity<Void> updateJobOfferCallStatus(@Valid @RequestBody ApplicantOfferRequest request) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();
        loggingService.info(uuid, this.getClass().getName(), "", "ApplicantOfferRequest : " + request.toString());
        applicantJobOfferService.updateJobOfferCallStatus(uuid, request);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Update Job Offer Notes")
    @PutMapping("/update-job-offer-notes")
    public ResponseEntity<Void> updateJobOfferNotes(@Valid @RequestBody ApplicantOfferRequest request) throws ServiceException {
        String uuid = generateUUIDService.generateUUID();

        loggingService.info(uuid, this.getClass().getName(), "", "ApplicantOfferRequest : " + request.toString());
        applicantJobOfferService.updateJobOfferNotes(uuid, request);
        return ResponseEntity.noContent().build();
    }

}
