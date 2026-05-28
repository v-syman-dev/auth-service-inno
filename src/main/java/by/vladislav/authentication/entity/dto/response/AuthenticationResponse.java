package by.vladislav.authentication.entity.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record AuthenticationResponse(
    @Schema(description = "Access token") 
    String accessToken,
    @Schema(description = "Refresh token") 
    String refreshToken) {
}
