package ra.identityservice.service;

import ra.identityservice.model.dto.request.RefreshTokenRequest;
import ra.identityservice.model.dto.response.JWTResponse;
import ra.identityservice.model.entity.RefreshToken;

public interface RefreshTokenService {
    RefreshToken createRefreshToken(String userId);
    RefreshToken verifyRefreshToken(RefreshToken refreshToken);
    JWTResponse refreshToken(RefreshTokenRequest refreshTokenRequest);
}
