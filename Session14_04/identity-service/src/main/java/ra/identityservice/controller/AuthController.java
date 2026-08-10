package ra.identityservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ra.identityservice.model.dto.request.RefreshTokenRequest;
import ra.identityservice.model.dto.request.UserLoginDTO;
import ra.identityservice.model.dto.request.UserRegisterDTO;
import ra.identityservice.model.dto.response.ApiResponse;
import ra.identityservice.service.RefreshTokenService;
import ra.identityservice.service.UserService;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;
    private final RefreshTokenService refreshTokenService;
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<?>> register(@Valid @RequestBody UserRegisterDTO userRegisterDTO) {
        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Tạo tài khoản thành công!",
                userService.registerUser(userRegisterDTO),
                null,
                LocalDateTime.now()
        ), HttpStatus.CREATED);
    }
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<?>> login(@Valid @RequestBody UserLoginDTO userLoginDTO) {
        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Đăng nhập thành công!",
                userService.loginUser(userLoginDTO),
                null,
                LocalDateTime.now()
        ), HttpStatus.OK);
    }
    @GetMapping("/test-token")
    public ResponseEntity<ApiResponse<?>> testToken(@RequestParam String username) {
        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "test token thành công!",
                userService.testToken(username),
                null,
                LocalDateTime.now()
        ), HttpStatus.OK);
    }
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<?>> refreshToken(@Valid @RequestBody RefreshTokenRequest refreshTokenRequest) {
        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Lấy lại token thành công!",
                refreshTokenService.refreshToken(refreshTokenRequest),
                null,
                LocalDateTime.now()
        ), HttpStatus.OK);
    }
    @PostMapping("/logout")
        public ResponseEntity<ApiResponse<?>> logout(@RequestHeader("Authorization") String authHeader) {
            userService.logout(authHeader);
            return new ResponseEntity<>(new ApiResponse<>(
                    true,
                    "Đăng xuất thành công!",
                    null,
                    null,
                    LocalDateTime.now()
            ), HttpStatus.OK);
        }
}
