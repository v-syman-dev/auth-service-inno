package by.vladislav.authentication.service;

import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import by.vladislav.authentication.entity.JwtPayload;
import by.vladislav.authentication.entity.UserDetailsImpl;
import by.vladislav.authentication.exception.CustomJwtException;
import by.vladislav.authentication.parser.RSAKeyParser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class JwtService {

  private static final String ROLES_CLAIM = "roles";
  private static final String TYPE_CLAIM = "typ";
  private static final String ACCESS_TYPE = "ACCESS";
  private static final String REFRESH_TYPE = "REFRESH";
  private static final String SERVICE_NAME = "AUTH-SERVICE";

  private final RSAKeyParser keyParser;

  @Value("${jwt.refresh.expiration}")
  private Long refreshExpiration;

  @Value("${jwt.access.expiration}")
  private Long accessExpiration;

  @Value("${jwt.private-path}")
  private Resource privateKeyResource;

  @Value("${jwt.public-path}")
  private Resource publicKeyResource;

  private RSAPrivateKey privateKey;

  private RSAPublicKey publicKey;

  public JwtService(RSAKeyParser rsaKeyParser) {
    this.keyParser = rsaKeyParser;
  }

  @PostConstruct
  public void init() throws Exception {
    privateKey = keyParser.loadPrivate(privateKeyResource);
    publicKey = keyParser.loadPublic(publicKeyResource);
  }

  public String generateAccessToken(UserDetailsImpl userDetails) {
    List<String> roles = userDetails.getAuthorities().stream()
        .map(GrantedAuthority::getAuthority)
        .collect(Collectors.toList());

    return Jwts.builder()
        .subject(String.valueOf(userDetails.getId()))
        .claim(ROLES_CLAIM, roles)
        .claim(TYPE_CLAIM, ACCESS_TYPE)
        .issuer(SERVICE_NAME)
        .issuedAt(new Date(System.currentTimeMillis()))
        .expiration(new Date(System.currentTimeMillis() + accessExpiration))
        .signWith(privateKey, Jwts.SIG.RS256)
        .compact();
  }

  public String generateRefreshToken(UserDetailsImpl userDetails) {
    return Jwts.builder()
        .subject(String.valueOf(userDetails.getId()))
        .claim(TYPE_CLAIM, REFRESH_TYPE)
        .issuer(SERVICE_NAME)
        .issuedAt(new Date(System.currentTimeMillis()))
        .expiration(new Date(System.currentTimeMillis() + refreshExpiration))
        .signWith(privateKey, Jwts.SIG.RS256)
        .compact();
  }

  public JwtPayload parse(String token) {
    try {
      Claims claims = Jwts.parser()
          .verifyWith(publicKey)
          .build()
          .parseSignedClaims(token)
          .getPayload();

      return new JwtPayload(
          Long.parseLong(claims.getSubject()),
          getRoleFromClaim(claims),
          claims.get(TYPE_CLAIM, String.class),
          claims.getIssuer(),
          claims.getIssuedAt(),
          claims.getExpiration());

    } catch (ExpiredJwtException e) {
      throw new CustomJwtException("JWT expired");
    } catch (Exception e) {
      throw new CustomJwtException("JWT invalid");
    }
  }

  private String getRoleFromClaim(Claims claims){
    Object role = claims.get(ROLES_CLAIM);
    return role.toString();
  }

  public void validateAccessToken(JwtPayload payload) {
    if (!ACCESS_TYPE.equals(payload.type())) {
      log.info(ACCESS_TYPE + "==" + payload.type());
      throw new CustomJwtException("Invalid token type");
    }

    if (!SERVICE_NAME.equals(payload.issuer())) {
      throw new CustomJwtException("Invalid token issuer");
    }

    if (payload.expiration().before(new Date())) {
      throw new CustomJwtException("Token expired");
    }
  }

  public void validateRefreshToken(JwtPayload payload) {
    if (!REFRESH_TYPE.equals(payload.type())) {
      throw new CustomJwtException("Invalid token type");
    }

    if (!SERVICE_NAME.equals(payload.issuer())) {
      throw new CustomJwtException("Invalid token issuer");
    }

    if (payload.expiration().before(new Date())) {
      throw new CustomJwtException("Token expired");
    }
  }
}
