package com.example.user.config;

import com.example.user.entity.Role;
import com.example.user.entity.RoleName;
import com.example.user.repository.RoleRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class DataLoader {

    @Bean
    CommandLineRunner initDatabase(RoleRepository roleRepository) {
        return args -> {
            // Check if roles exist, if not, create them
            if (roleRepository.findByName(RoleName.ROLE_USER).isEmpty()) {
                roleRepository.save(Role.builder().name(RoleName.ROLE_USER).build());
                log.info("Initialized ROLE_USER.");
            }
            if (roleRepository.findByName(RoleName.ROLE_ADMIN).isEmpty()) {
                roleRepository.save(Role.builder().name(RoleName.ROLE_ADMIN).build());
                log.info("Initialized ROLE_ADMIN.");
            }
        };
    }
}