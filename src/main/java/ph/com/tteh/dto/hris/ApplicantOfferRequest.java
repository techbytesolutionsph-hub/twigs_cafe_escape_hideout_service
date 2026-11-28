package ph.com.tteh.dto.hris;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import ph.com.tteh.enums.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Applicant Job Offer Request")
public class ApplicantOfferRequest {

    private Long id;
    private String jobOrderNo;
    private Long applicantId;
    private String hiringManagerId;
    private EmployeePosition positionTitle;
    private EmploymentType employmentType;
    private BigDecimal proposedSalary;
    private SalaryType salaryPeriod;
    private String workLocation;
    private LocalDate proposedStartDate;
    private LocalDate expirationDate;
    private String offerNotes;

    private String offerFileName;
    private String offerLetterUrl;
    private String offerLetterPublicId;

    private OfferStatus offerStatus;

    private List<ApplicantOfferCallRequest> offerCalls;

    @Getter
    @Setter
    @NoArgsConstructor
    public static class ApplicantOfferCallRequest {

        private Long id;

        private MeetingMethod callMethod;
        private OfferCallStatus callStatus;

        private LocalDate callDate;
        private LocalTime callTime;

        private String meetingLink;
        private String callNotes;
    }
}
