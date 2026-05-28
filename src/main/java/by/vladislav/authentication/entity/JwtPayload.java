package by.vladislav.authentication.entity;

import java.util.Date;

public record JwtPayload(
    long id,

    String role,

    String type,

    String issuer,

    Date issuedAt,

    Date expiration) {
}
