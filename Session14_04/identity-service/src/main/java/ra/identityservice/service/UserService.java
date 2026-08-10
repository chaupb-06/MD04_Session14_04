package ra.identityservice.service;

import ra.identityservice.model.dto.request.UserLoginDTO;
import ra.identityservice.model.dto.request.UserRegisterDTO;
import ra.identityservice.model.dto.response.JWTResponse;
import ra.identityservice.model.dto.response.UserResponseDTO;

import java.util.List;

public interface UserService {
    UserResponseDTO registerUser(UserRegisterDTO userRegisterDTO);
    JWTResponse loginUser(UserLoginDTO userLoginDTO);
    String testToken(String username);
    void logout(String authHeader);
}
