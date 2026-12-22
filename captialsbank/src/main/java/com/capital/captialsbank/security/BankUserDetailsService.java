package com.capital.captialsbank.security;

import com.capital.captialsbank.model.User;
import com.capital.captialsbank.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BankUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {
        User user = userRepository.findByMobileNumber(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));

        String role = user.getRole() == null ? "USER" : user.getRole().name();
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getMobileNumber())
                .password(user.getPassword())
                .roles(role)
                .disabled(user.getStatus() != null
                        && user.getStatus().name().equals("INACTIVE"))
                .build();
    }
}
