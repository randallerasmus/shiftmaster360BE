package za.co.byteservices.shiftmaster360be.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import za.co.byteservices.shiftmaster360be.auth.*;
import za.co.byteservices.shiftmaster360be.utils.JwtUtils;
import za.co.byteservices.shiftmaster360be.dto.LoginRequestDto;
import za.co.byteservices.shiftmaster360be.dto.LoginResponseDto;
import za.co.byteservices.shiftmaster360be.dto.TokenRefreshRequestDto;
import za.co.byteservices.shiftmaster360be.dto.TokenRefreshResponseDto;
import za.co.byteservices.shiftmaster360be.models.User;
import za.co.byteservices.shiftmaster360be.repositories.UserRepository;
import za.co.byteservices.shiftmaster360be.services.RefreshTokenService;

import java.time.Instant;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {


    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final RefreshTokenService refreshTokenService;


    public AuthController(AuthenticationManager authenticationManager,
                          UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          JwtUtils jwtUtils,
                          RefreshTokenService refreshTokenService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
        this.refreshTokenService = refreshTokenService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequestDto loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsernameOrEmail(), loginRequest.getPassword())
        );


        var principal = (org.springframework.security.core.userdetails.User) authentication.getPrincipal();
        String jwt = jwtUtils.generateJwtToken(principal.getUsername(), principal.getAuthorities().iterator().next().getAuthority());


        User user = userRepository.findByUsername(principal.getUsername()).orElse(null);
        if (user == null) user = userRepository.findByEmail(principal.getUsername()).orElse(null);


        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);


        LoginResponseDto response = new LoginResponseDto();
        response.setAccessToken(jwt);
        response.setRefreshToken(refreshToken.getToken());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestBody TokenRefreshRequestDto request) {
        String requestToken = request.getRefreshToken();
        RefreshToken token = refreshTokenService.findByToken(requestToken);
        if (token == null || refreshTokenService.isTokenExpired(token)) {
            return ResponseEntity.badRequest().body("Invalid or expired refresh token");
        }


        String newJwt = jwtUtils.generateJwtToken(token.getUser().getUsername(), token.getUser().getRole());
        TokenRefreshResponseDto resp = new TokenRefreshResponseDto();
        resp.setAccessToken(newJwt);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            return ResponseEntity.badRequest().body("Username is already taken!");
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            return ResponseEntity.badRequest().body("Email is already in use!");
        }


        user.setPassword(passwordEncoder.encode(user.getPassword()));
        if (user.getRole() == null) user.setRole("ROLE_EMPLOYEE");
        user.setCreatedAt(Instant.now());
        userRepository.save(user);
        return ResponseEntity.ok("User registered successfully");
    }


    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestBody TokenRefreshRequestDto request) {
        RefreshToken token = refreshTokenService.findByToken(request.getRefreshToken());
        if (token != null) {
            refreshTokenService.deleteByUserId(token.getUser().getId());
        }
        return ResponseEntity.ok("Logged out");
    }
}
