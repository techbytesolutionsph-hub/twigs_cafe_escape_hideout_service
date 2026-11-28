package ph.com.tteh.dto.hris;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import ph.com.tteh.enums.MeetingMethod;
import ph.com.tteh.enums.OfferCallStatus;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Applicant Offer Call Request")
public class ApplicantOfferCallRequest {

    private Long id;
    private String jobOrderNo;

    private MeetingMethod callMethod;
    private OfferCallStatus callStatus;

    private LocalDate callDate;
    private LocalTime callTime;

    private String meetingLink;
}
