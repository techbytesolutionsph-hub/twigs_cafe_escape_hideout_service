package ph.com.tteh.dto.settings;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class AppBranchRequest {

    private String branchCode;
    private String branchName;
    private String address;
}
