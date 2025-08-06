package kz.alken1t.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(name = "Пользователь",description = "Сущность пользователя")
public class UserAuthDTO {
    @Schema(description = "Никнейм пользователя", example = "durov777")
    private String name;
    @Schema(description = "Пароль пользователя", example = "durov")
    private String password;
    @Schema(description = "Email пользователя", example = "durov@gmail.com")
    private String email;
}