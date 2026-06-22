package com.it211_ss20_01.config;

import com.it211_ss20_01.entity.Employee;
import com.it211_ss20_01.entity.Role;
import com.it211_ss20_01.repository.EmployeeRepository;
import com.it211_ss20_01.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer
        implements CommandLineRunner {

    private final EmployeeRepository employeeRepository;

    private final RoleRepository roleRepository;

    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        if (employeeRepository.count() > 0) {
            return;
        }

        Role adminRole =
                roleRepository.save(
                        Role.builder()
                                .name("ROLE_ADMIN")
                                .build()
                );

        Employee admin =
                Employee.builder()
                        .username("admin")
                        .password(
                                passwordEncoder.encode(
                                        "admin123"
                                )
                        )
                        .active(true)
                        .roles(Set.of(adminRole))
                        .build();

        employeeRepository.save(admin);

        System.out.println(
                "admin/admin123 created"
        );
    }
}