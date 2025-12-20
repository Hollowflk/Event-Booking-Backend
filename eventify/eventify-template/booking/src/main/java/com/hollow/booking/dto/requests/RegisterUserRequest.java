package com.hollow.booking.dto.requests;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.Length;

@Schema(description = "Запрос на регистрацию в системе.")
public record RegisterUserRequest(

        @NotNull
        @NotBlank
        @Email
        @Schema(description = "Электронная почта для регистрации.", example = "example@gmail.com")
        String email,

        @NotNull
        @Length(min = 8, max = 20)
        @Schema(description = "Пароль для регистрации.")
        String password
) {
}
