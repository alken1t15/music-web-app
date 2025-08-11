package kz.alken1t.backend.exception;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Schema(name = "Обработка ошибки",description = "Информация об ошибке")
public class Violation {
    @Schema(description = "Название поле в котором ошибка")
    private final String fieldName;
    @Schema(description = "Сообщение об ошибке")
    private final String message;
}