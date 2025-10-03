package za.co.byteservices.shiftmaster360be.models;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;


@Entity(name = "AuthUser")
@Table(name = "auth_users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(unique = true, nullable = false)
    private String username;


    @Column(unique = true, nullable = false)
    private String email;


    @Column(nullable = false)
    private String password;


    @Column(nullable = false)
    private String role; // ROLE_ADMIN, ROLE_MANAGER, ROLE_EMPLOYEE


    private boolean enabled = true;


    private Instant createdAt = Instant.now();

    private Instant updatedAt = Instant.now();
}
