package za.co.byteservices.shiftmaster360be.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import za.co.byteservices.shiftmaster360be.auth.RefreshToken;
import za.co.byteservices.shiftmaster360be.models.User;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByToken(String token);
    void deleteByUser(User user);
}
