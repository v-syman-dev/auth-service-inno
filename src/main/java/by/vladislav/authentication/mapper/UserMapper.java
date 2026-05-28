package by.vladislav.authentication.mapper;

import org.springframework.stereotype.Component;

import by.vladislav.authentication.entity.User;
import by.vladislav.authentication.entity.dto.response.UserResponse;

@Component
public class UserMapper {
  public UserResponse toResponse(User user) {
    return new UserResponse(
        user.getId(),
        user.getUsername(),
        user.getRole());
  }
}
