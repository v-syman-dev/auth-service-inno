package by.vladislav.authentication.service;

import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import by.vladislav.authentication.entity.JwtPayload;
import by.vladislav.authentication.entity.Role;
import by.vladislav.authentication.entity.Token;
import by.vladislav.authentication.entity.User;
import by.vladislav.authentication.entity.UserDetailsImpl;
import by.vladislav.authentication.entity.dto.request.LoginRegisterRequest;
import by.vladislav.authentication.entity.dto.response.AuthenticationResponse;
import by.vladislav.authentication.entity.dto.response.UserRegisteredEvent;
import by.vladislav.authentication.entity.dto.response.UserResponse;
import by.vladislav.authentication.exception.EntityAlreadyExistsException;
import by.vladislav.authentication.exception.EntityNotFoundException;
import by.vladislav.authentication.mapper.UserMapper;
import by.vladislav.authentication.repository.RoleRepository;
import by.vladislav.authentication.repository.TokenRepository;
import by.vladislav.authentication.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@AllArgsConstructor
@Service
public class AuthService {

  private static final String ROLE_USER = "ROLE_USER";

  private static final String USER_SERVICE_PATH = "/internal/users";

  private final TokenRepository tokenRepository;

  private final UserRepository userRepository;

  private final RoleRepository roleRepository;

  private final AuthenticationManager authenticationManager;

  private final JwtService jwtService;

  private final PasswordEncoder passwordEncoder;

  private final UserMapper userMapper;

  private final RestClient userServiceRestClient;

  @Transactional
  public UserResponse register(LoginRegisterRequest registerRequest) {

    Role role = roleRepository.findByName(ROLE_USER).orElseThrow(
        () -> new EntityNotFoundException("ROLE", "name", ROLE_USER));

    if (userRepository.existsByUsername(registerRequest.username())) {
      throw new EntityAlreadyExistsException("Username already exists");
    }

    User newUser = User.builder()
        .username(registerRequest.username())
        .password(passwordEncoder.encode(registerRequest.password()))
        .role(role)
        .build();

    User savedUser = userRepository.save(newUser);

    UserRegisteredEvent event = new UserRegisteredEvent(
        savedUser.getId(),
        savedUser.getUsername());

    try {
      userServiceRestClient.post()
          .uri(USER_SERVICE_PATH)
          .contentType(MediaType.APPLICATION_JSON)
          .body(event)
          .retrieve()
          .toBodilessEntity();

    } catch (Exception e) {
      throw new RuntimeException("User registration failed(user service in not responding)", e);
    }

    return userMapper.toResponse(savedUser);
  }

  @Transactional
  public AuthenticationResponse login(LoginRegisterRequest loginRequest) {
    Authentication auth = authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(loginRequest.username(), loginRequest.password()));

    UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();

    User user = userRepository.findById(userDetails.getId()).orElseThrow(
        () -> new EntityNotFoundException("USER", "id", userDetails.getId()));

    String accessToken = jwtService.generateAccessToken(userDetails);
    String refreshToken = jwtService.generateRefreshToken(userDetails);

    Token token = Token.builder()
        .refreshToken(refreshToken)
        .user(user)
        .build();

    tokenRepository.save(token);

    return new AuthenticationResponse(accessToken, refreshToken);
  }

  @Transactional
  public AuthenticationResponse refreshToken(String incomingRefreshToken) {
    JwtPayload payload = jwtService.parse(incomingRefreshToken);

    jwtService.validateRefreshToken(payload);

    User user = userRepository.findById(payload.id())
        .orElseThrow(
            () -> new EntityNotFoundException("USER", "id", payload.id()));

    Token existingToken = tokenRepository.findByRefreshToken(incomingRefreshToken)
        .orElseThrow(
            () -> new EntityNotFoundException("REFRESH_TOKEN", "refresh token", incomingRefreshToken));

    if (!existingToken.getUser().getId().equals(user.getId())) {
      throw new RuntimeException("Something went wrong with refreshToken and user(id not matched)");
    }

    UserDetailsImpl userDetails = UserDetailsImpl.fromUser(user);

    String newAccessToken = jwtService.generateAccessToken(userDetails);
    String newRefreshToken = jwtService.generateRefreshToken(userDetails);

    tokenRepository.deleteByRefreshToken(incomingRefreshToken);

    Token newToken = Token.builder()
        .refreshToken(newRefreshToken)
        .user(user)
        .build();

    tokenRepository.save(newToken);

    return new AuthenticationResponse(newAccessToken, newRefreshToken);
  }

}
