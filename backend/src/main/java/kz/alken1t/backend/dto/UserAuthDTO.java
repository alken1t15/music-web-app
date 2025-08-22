package kz.alken1t.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(name = "Авторизация пользователя", description = "Авторизация пользователя")
public class UserAuthDTO {
    @Email
    @NotEmpty
    @Schema(description = "Email пользователя", example = "durov@gmail.com")
    private String email;
    @NotEmpty
    @Schema(description = "Пароль пользователя", example = "durov")
    private String password;
}