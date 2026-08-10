package ra.identityservice.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ra.identityservice.model.dto.request.RefreshTokenRequest;
import ra.identityservice.model.dto.response.JWTResponse;
import ra.identityservice.model.entity.RefreshToken;
import ra.identityservice.model.entity.User;
import ra.identityservice.repository.RefreshTokenRepository;
import ra.identityservice.repository.UserRepository;
import ra.identityservice.security.jwt.JWTProvider;
import ra.identityservice.security.principal.CustomUserDetails;
import ra.identityservice.service.RefreshTokenService;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JWTProvider jwtProvider;

    @Override
    public RefreshToken createRefreshToken(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("user not found"));
        refreshTokenRepository.deleteByUser(user);
        RefreshToken refreshToken = RefreshToken.builder()
                .token(UUID.randomUUID().toString())
                .expiryDate(LocalDateTime.now().plusSeconds(jwtProvider.getRefreshExpiration()))
                .user(user)
                .build();
        return refreshTokenRepository.save(refreshToken);
    }

    @Override
    public RefreshToken verifyRefreshToken(RefreshToken refreshToken) {
        if (refreshToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            refreshTokenRepository.delete(refreshToken);
            throw new RuntimeException("refresh token expired");
        }
        return refreshToken;
    }

    @Override
    @Transactional
    public JWTResponse refreshToken(RefreshTokenRequest refreshTokenRequest) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(refreshTokenRequest.getRefreshToken())
                .orElseThrow(() -> new RuntimeException("refresh token not found"));
        if (refreshToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            refreshTokenRepository.delete(refreshToken);
            throw new RuntimeException("refresh token expired");
        }
        User user = refreshToken.getUser();
        refreshTokenRepository.delete(refreshToken);
        refreshTokenRepository.flush();

        CustomUserDetails userDetails = new CustomUserDetails();
        String newAccessToken = jwtProvider.generateToken(userDetails);
        RefreshToken newRefreshToken = createRefreshToken(user.getId());
        return JWTResponse.builder()
                .username(user.getUsername())
                .authorities(userDetails.getAuthorities())
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken.getToken())
                .build();
    }
}
