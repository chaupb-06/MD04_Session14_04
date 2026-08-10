package ra.identityservice.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ra.identityservice.constants.RoleType;

import java.util.List;

@Entity
@Table(name = "users")
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "user_id")
    private String id;
    @Column(length = 200, nullable = false, unique = true)
    private String username;
    @Column(length = 200, nullable = false)
    private String password;
    @Column(length = 50, nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private RoleType role = RoleType.ROLE_USER;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "user")
    private List<RefreshToken> refreshTokens;
}
