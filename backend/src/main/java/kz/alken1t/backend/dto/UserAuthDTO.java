package kz.alken1t.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(name = "Пользователь", description = "Сущность пользователя")
public class UserAuthDTO {
    @Schema(description = "Никнейм пользователя", example = "durov777")
    private String username;
    @Schema(description = "Пароль пользователя", example = "durov")
    private String password;
    @Schema(description = "Email пользователя", example = "durov@gmail.com")
    private String email;
    @Schema(description = "Дата рождения", example = "1984-10-10")
    private LocalDate birthdate;
    @Schema(description = "Страна пользователя", example = "Россия")
    private String country;
}