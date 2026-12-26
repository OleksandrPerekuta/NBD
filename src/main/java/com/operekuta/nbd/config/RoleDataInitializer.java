package com.operekuta.nbd.config;

import com.operekuta.nbd.entity.Role;
import com.operekuta.nbd.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RoleDataInitializer {

    @Bean
    public CommandLineRunner initializeRoles(RoleRepository roleRepository) {
        return args -> {
            createRoleIfMissing(roleRepository, Role.USER);
            createRoleIfMissing(roleRepository, Role.ADMIN);
        };
    }

    private void createRoleIfMissing(RoleRepository roleRepository, String roleName) {
        if (roleRepository.findByName(roleName).isEmpty()) {
            roleRepository.save(new Role(roleName));
        }
    }
}
