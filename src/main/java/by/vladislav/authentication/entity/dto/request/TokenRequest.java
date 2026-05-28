package by.vladislav.authentication.entity.dto.request;

import jakarta.validation.constraints.NotBlank;

public record TokenRequest(
    @NotBlank(message = "Token cannot be empty") 
    String token) {
}
