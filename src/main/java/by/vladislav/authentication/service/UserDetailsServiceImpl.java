package by.vladislav.authentication.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

import by.vladislav.authentication.entity.User;
import by.vladislav.authentication.entity.UserDetailsImpl;
import by.vladislav.authentication.repository.UserRepository;
import lombok.AllArgsConstructor;

@AllArgsConstructor
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

  private final UserRepository userRepository;

  @Override
  public UserDetails loadUserByUsername(String username) {
    User user = userRepository.findByUsername(username).orElseThrow();

    return UserDetailsImpl.fromUser(user);
  }

  public UserDetails loadUserById(Long id) {
    User user = userRepository.findById(id).orElseThrow();

    return UserDetailsImpl.fromUser(user);
  }

}
