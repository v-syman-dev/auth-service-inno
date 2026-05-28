package by.vladislav.authentication.entity.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRegisterRequest(

  @NotBlank(message = "Username is required")
  @Size(min = 4, max = 50, message = "Username should be between 4 and 50 symbols")
  String username,

  @NotBlank(message = "Password is required")
  @Size(min = 5, max = 50, message = "Password should be between 5 and 50 symbols")
  String password
) {
}
