package ph.com.tteh.dto.settings;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class AppBranchResponse {

    private Long branchId;
    private String branchCode;
    private String branchName;
    private String address;
    private Boolean isActive;

}
