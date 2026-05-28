package by.vladislav.authentication.filter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import by.vladislav.authentication.config.GatewayProperty;
import by.vladislav.authentication.entity.JwtPayload;
import by.vladislav.authentication.entity.UserDetailsImpl;
import by.vladislav.authentication.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class AuthTokenFilter extends OncePerRequestFilter {

  private static final String BEARER_PREFIX = "Bearer ";
  private static final int BEARER_PREFIX_LENGTH = BEARER_PREFIX.length();

  private final JwtService jwtService;
  private final List<String> publicPaths;

  public AuthTokenFilter(JwtService jwtService,
      GatewayProperty properties) {
    this.jwtService = jwtService;
    this.publicPaths = properties.getPublicPaths();
  }

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
      FilterChain filterChain)
      throws ServletException, IOException {
    try {
      String path = request.getRequestURI();

      if (publicPaths.stream().anyMatch(p -> path.startsWith(p))) {
        filterChain.doFilter(request, response);
        return;
      }

      String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

      if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
        filterChain.doFilter(request, response);
        return;
      }

      String jwt = authHeader.substring(BEARER_PREFIX_LENGTH);

      JwtPayload payload = jwtService.parse(jwt);

      jwtService.validateAccessToken(payload);

      if (SecurityContextHolder.getContext().getAuthentication() == null) {
        List<SimpleGrantedAuthority> authorities = Collections
            .singletonList(new SimpleGrantedAuthority(payload.role()));

        UserDetails userDetails = new UserDetailsImpl(
            payload.id(),
            null,
            null,
            authorities);

        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
            userDetails,
            null,
            userDetails.getAuthorities());

        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

        SecurityContextHolder.getContext().setAuthentication(authentication);

      }
    } catch (Exception e) {
      throw e;
    }

    filterChain.doFilter(request, response);
  }
}
