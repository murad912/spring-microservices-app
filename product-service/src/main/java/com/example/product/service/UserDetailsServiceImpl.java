package com.example.product.service;


import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User; // Use Spring Security's User
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class UserDetailsServiceImpl implements UserDetailsService {

    // This method is primarily used by the JwtAuthFilter to populate SecurityContext
    // The actual user details and authentication are handled by the User Service.
    // Here, we just return a simple UserDetails object based on the username from JWT.
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // In a real microservices setup, if more user details (like specific roles
        // not present in JWT, or additional profile info) are needed, you might
        // make an internal call to the User Service here.
        // For this example, we'll assume roles are sufficient from JWT or
        // we use a default role.

        // For demonstration, let's assume all authenticated users from User Service have 'ROLE_USER'
        // If your JWT contains roles, you would extract them from the JWT claims in JwtAuthFilter
        // and then construct the authorities here.
        // However, since JwtAuthFilter populates the roles directly after extracting them from JWT,
        // this method primarily serves to satisfy UserDetailsService contract for SecurityContextHolder.

        // For simplicity, let's assume if the username is extracted, they are 'USER'.
        // In a real scenario, you'd extract roles from JWT claims.
        // For this dummy UserDetails, we'll just create a user with a default role.
        log.debug("Loading dummy UserDetails for username: {}", username);
        List<GrantedAuthority> authorities = Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"));
        // You could also extract roles from JWT payload and pass them to this service if needed.
        // For a true role-based system, the JWT from User Service should contain roles.
        // The JwtAuthFilter would then extract these and set them in the Authentication object.
        return new User(username, "", authorities); // Password is not needed here as it's already authenticated
    }
}
