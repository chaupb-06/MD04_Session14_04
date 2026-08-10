package ra.identityservice.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ra.identityservice.model.dto.request.UserLoginDTO;
import ra.identityservice.model.dto.request.UserRegisterDTO;
import ra.identityservice.model.dto.response.JWTResponse;
import ra.identityservice.model.dto.response.UserResponseDTO;
import ra.identityservice.model.entity.RefreshToken;
import ra.identityservice.model.entity.User;
import ra.identityservice.repository.RefreshTokenRepository;
import ra.identityservice.repository.UserRepository;
import ra.identityservice.security.jwt.JWTProvider;
import ra.identityservice.security.principal.CustomUserDetails;
import ra.identityservice.service.RefreshTokenService;
import ra.identityservice.service.UserService;

import java.util.Collections;
import java.util.Date;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JWTProvider jwtProvider;
    private final RefreshTokenService refreshTokenService;
    private final StringRedisTemplate stringRedisTemplate;
    private final RefreshTokenRepository refreshTokenRepository;

    @Override
    public UserResponseDTO registerUser(UserRegisterDTO userRegisterDTO) {
        User user = User.builder()
                .username(userRegisterDTO.getUsername())
                .password(passwordEncoder.encode(userRegisterDTO.getPassword()))
                .role(userRegisterDTO.getRole())
                .build();
        userRepository.save(user);
        return UserResponseDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .role(user.getRole())
                .build();
    }

    @Override
    public JWTResponse loginUser(UserLoginDTO userLoginDTO) {
        try {
            Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(userLoginDTO.getUsername(), userLoginDTO.getPassword()));
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            String accessToken = jwtProvider.generateToken(userDetails);
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(userDetails.getUserId());
            return JWTResponse.builder()
                    .username(userDetails.getUsername())
                    .authorities(userDetails.getAuthorities())
                    .accessToken(accessToken)
                    .refreshToken(refreshToken.getToken())
                    .build();
        }
        catch (Exception e) {
            log.error("username or password incorrect, {}", e.getMessage());
            throw new UsernameNotFoundException("username or password incorrect " + e.getMessage());
        }
    }

    @Override
    public String testToken(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("username not found"));
        CustomUserDetails customUserDetails = CustomUserDetails.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities(Collections.singleton(new SimpleGrantedAuthority(user.getRole().toString())))
                .build();
        return jwtProvider.generateToken(customUserDetails);
    }

    @Override
    @Transactional
    public void logout(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new RuntimeException("Header Authorization Failed");
        }
        String token = authHeader.substring(7);
        String jti = jwtProvider.getJtiFromToken(token);
        Date expiration = jwtProvider.getExtractExpiration(token);
        String username = jwtProvider.getUsernameFromToken(token);
        Long remainingTtlMillis = expiration.getTime() - System.currentTimeMillis();
        if (remainingTtlMillis > 0) {
            stringRedisTemplate.opsForValue().set(
                    "blacklist:" + jti,
                    "revoked",
                    remainingTtlMillis,
                    TimeUnit.MILLISECONDS
            );
        }
        userRepository.findByUsername(username).ifPresent(refreshTokenRepository::deleteByUser);
    }
}
