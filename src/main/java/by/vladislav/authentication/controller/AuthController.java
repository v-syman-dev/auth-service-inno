package by.vladislav.authentication.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import by.vladislav.authentication.entity.JwtPayload;
import by.vladislav.authentication.entity.dto.request.LoginRegisterRequest;
import by.vladislav.authentication.entity.dto.request.TokenRequest;
import by.vladislav.authentication.entity.dto.response.AuthenticationResponse;
import by.vladislav.authentication.entity.dto.response.UserResponse;
import by.vladislav.authentication.service.AuthService;
import by.vladislav.authentication.service.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RequiredArgsConstructor
@RequestMapping("/auth")
@RestController
public class AuthController {

  private final AuthService authService;
  private final JwtService jwtService;

  @PostMapping("/signup")
  public ResponseEntity<UserResponse> signup(@Valid @RequestBody LoginRegisterRequest registerRequest) {
    return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(registerRequest));
  }

  @PostMapping("/signin")
  public ResponseEntity<AuthenticationResponse> signin(@Valid @RequestBody LoginRegisterRequest registerRequest) {
    return ResponseEntity.status(HttpStatus.CREATED).body(authService.login(registerRequest));
  }

  @PostMapping("/refresh")
  public ResponseEntity<AuthenticationResponse> refresh(@Valid @RequestBody TokenRequest request) {
    return ResponseEntity.status(HttpStatus.OK).body(authService.refreshToken(request.token()));
  }

  @PostMapping("/validate")
  public ResponseEntity<JwtPayload> validateAccessToken(@Valid @RequestBody TokenRequest request) {
    JwtPayload payload = jwtService.parse(request.token());

    jwtService.validateAccessToken(payload);

    return ResponseEntity.ok(payload);
  }

}
