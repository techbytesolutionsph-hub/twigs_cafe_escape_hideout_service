package ph.com.tteh.entity.pos;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ph.com.tteh.entity.common.BaseEntity;

@Getter
@Setter
@Entity
@Table(name = "tteh_app_pos_trm_device_details")
@NoArgsConstructor
@AllArgsConstructor
public class AppPosDeviceDetails extends BaseEntity {

    @Column(name = "device_name")
    private String deviceName;

    @Column(name = "device_type")
    private String deviceType;

    @Column(name = "operating_system")
    private String operatingSystem;

    @Column(name = "browser")
    private String browser;

    @Column(name = "browser_version")
    private String browserVersion;

    @Column(name = "platform")
    private String platform;

    @Column(name = "user_agent", columnDefinition = "TEXT")
    private String userAgent;

    @Column(name = "screen_resolution")
    private String screenResolution;

    @Column(name = "language")
    private String language;

    @Column(name = "time_zone")
    private String timeZone;

    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_id", nullable = false, unique = true)
    private AppPosTransaction transaction;
}
