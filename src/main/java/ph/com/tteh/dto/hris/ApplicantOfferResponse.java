package ph.com.tteh.dto.hris;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import ph.com.tteh.enums.EmployeePosition;
import ph.com.tteh.enums.EmploymentType;
import ph.com.tteh.enums.OfferStatus;
import ph.com.tteh.enums.SalaryType;
import ph.com.tteh.enums.MeetingMethod;
import ph.com.tteh.enums.OfferCallStatus;

@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Applicant Offer Response")
public class ApplicantOfferResponse {

    private Long id;
    private String jobOrderNo;

    private Long applicantId;
    private Long hiringManagerId;

    private String applicantFullName;
    private String hiringManagerFullName;

    private EmployeePosition positionTitle;
    private EmploymentType employmentType;

    private BigDecimal proposedSalary;
    private SalaryType salaryPeriod;
    private String workLocation;

    private LocalDate proposedStartDate;
    private LocalDate offerDate;
    private LocalDate expirationDate;

    private OfferStatus offerStatus;
    private String offerNotes;

    private String offerFileName;
    private String offerLetterUrl;
    private String offerLetterPublicId;

    private LocalDateTime sentAt;
    private LocalDateTime respondedAt;
    private LocalDateTime acceptedAt;

    private String declineReason;

    private LocalDateTime creationDate;
    private String createdBy;
    private LocalDateTime lastModificationDate;
    private String lastModifiedBy;

    private List<ApplicantOfferCallResponse> offerCalls;

    @Getter
    @Setter
    @NoArgsConstructor
    public static class ApplicantOfferCallResponse {

        private Long id;

        private MeetingMethod callMethod;
        private OfferCallStatus callStatus;

        private LocalDate callDate;
        private LocalTime callTime;

        private String meetingLink;
        private String callNotes;
    }
}