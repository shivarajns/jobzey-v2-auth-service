package com.jobzey.auth.security;
import com.jobzey.auth.entity.AuthUserEntity;
import com.jobzey.auth.repository.AuthUserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import java.util.Locale;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final AuthUserRepository authUserRepository;

    public CustomUserDetailsService(AuthUserRepository authUserRepository) {
        this.authUserRepository = authUserRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        AuthUserEntity user = authUserRepository.findByEmail(normalizedEmail).orElseThrow(
                () -> new UsernameNotFoundException("Invalid email or password"));
        return new CustomUserDetails(user);
    }
}