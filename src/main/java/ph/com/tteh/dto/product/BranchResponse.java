package ph.com.tteh.dto.product;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BranchResponse {

    private Long branchId;
    private String branchCode;
    private String branchName;
    private String address;
    private Boolean isActive;
}
