package by.vladislav.authentication.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import by.vladislav.authentication.entity.Token;
import java.util.Optional;


@Repository
public interface TokenRepository extends JpaRepository<Token, Long> {
  Optional<Token> findByRefreshToken(String refreshToken);

  void deleteByRefreshToken(String incomingRefreshToken);

}
