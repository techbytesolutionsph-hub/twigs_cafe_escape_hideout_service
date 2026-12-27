package ph.com.tteh.dto.pos.trm;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class DeviceDetailsRequest {

    private String deviceName;
    private String deviceType;

    private String operatingSystem;
    private String browser;
    private String browserVersion;

    private String platform;
    private String userAgent;

    private String screenResolution;
    private String language;
    private String timeZone;
}
