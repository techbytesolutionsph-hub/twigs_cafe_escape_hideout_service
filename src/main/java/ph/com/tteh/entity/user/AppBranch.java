package ph.com.tteh.entity.user;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "tteh_app_branch")
@NoArgsConstructor
@AllArgsConstructor
public class AppBranch implements Serializable {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column(name = "branch_id")
        private Long branchId;

        @Column(name = "branch_code", nullable = false, unique = true)
        private String branchCode;

        @Column(name = "branch_name", nullable = false)
        private String branchName;

        @Column(name = "address")
        private String address;

        @Column(name = "is_active")
        private boolean isActive = true;

        @JsonManagedReference(value = "branch-users")
        @OneToMany(mappedBy = "branch", fetch = FetchType.LAZY)
        private Set<AppUser> users = new HashSet<>();
}
