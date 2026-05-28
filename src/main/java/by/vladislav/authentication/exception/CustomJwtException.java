package by.vladislav.authentication.exception;

public class CustomJwtException extends RuntimeException {
  public CustomJwtException(String text) {
    super(text);
  }
}
