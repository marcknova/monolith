package com.automarket.inventory.config;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

// Inventory-service validates JWT only — no local user DB.
// Authorities are resolved from the "role" claim in the token by JwtAuthenticationFilter.
@Service
public class InventoryUserDetailsService implements UserDetailsService {

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return User.withUsername(username)
                .password("")
                .authorities(List.of())
                .build();
    }
}
