package by.vladislav.authentication.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Builder
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "tokens", indexes = {
    @Index(name = "idx_tokens_refresh_token", columnList = "refresh_token", unique = true),
    @Index(name = "idx_tokens_user_id", columnList = "user_id")
})
@Entity
public class Token {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(columnDefinition = "TEXT", name = "refresh_token", nullable = false, unique = true)
  private String refreshToken;

  @ManyToOne
  @JoinColumn(name = "user_id", nullable = false)
  private User user;
}
