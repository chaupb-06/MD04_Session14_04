package ra.identityservice.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class UserLoginDTO {
    @NotBlank(message = "Không được để trống tên đăng nhập!")
    private String username;
    @NotBlank(message = "Không được để trống mật khẩu!")
    private String password;
}
