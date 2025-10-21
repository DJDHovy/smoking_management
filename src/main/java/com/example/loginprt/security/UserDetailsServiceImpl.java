package com.example.loginprt.security;

import java.util.List;

import com.example.loginprt.repository.UserRepository;
import com.example.loginprt.models.User;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User u = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));

        return new UserPrincipal(
                u.getId(),
                u.getEmail(),          // subject
                u.getPassword(),       // 반드시 인코딩된 해시여야 함(BCrypt 등)
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );
    }
}
