package kz.alken1t.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(name = "Регистрация пользователя", description = "Регистрация пользователя")
public class UserRegisterDTO {
    @Schema(description = "Никнейм пользователя", example = "durov777")
    @NotEmpty
    private String username;
    @NotEmpty
    @Schema(description = "Пароль пользователя", example = "durov")
    private String password;
    @Email
    @NotEmpty
    @Schema(description = "Email пользователя", example = "durov@gmail.com")
    private String email;
    @NotNull
    @Schema(description = "Дата рождения", example = "1984-10-10")
    private LocalDate birthdate;
    @NotEmpty
    @Schema(description = "Страна пользователя", example = "Россия")
    private String country;
}
