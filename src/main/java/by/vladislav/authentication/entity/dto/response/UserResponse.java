package by.vladislav.authentication.entity.dto.response;

import by.vladislav.authentication.entity.Role;
import io.swagger.v3.oas.annotations.media.Schema;

public record UserResponse(
    @Schema(description = "Unique identifier", example = "10", accessMode = Schema.AccessMode.READ_ONLY) 
    Long id,

    @Schema(description = "User first name", example = "Vladislav", accessMode = Schema.AccessMode.READ_ONLY) 
    String username,

    @Schema(description = "User role", example = "ROLE_USER", accessMode = Schema.AccessMode.READ_ONLY) 
    Role role) {
}
