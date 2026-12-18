package com.khanh.job.user_service.config;

import com.github.javafaker.Faker;
import com.khanh.job.domain.enums.user.UserRole;
import com.khanh.job.user_service.entity.Role;
import com.khanh.job.user_service.entity.UserEntity;
import com.khanh.job.user_service.repository.UserRepository;
import com.khanh.job.user_service.service.RoleQueryService;
import com.khanh.job.utils.BaseSpecification;
import jakarta.transaction.Transactional;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleQueryService roleQueryService;

    @Override
    @Transactional
    public void run(String... args) {

        if (userRepository.count(BaseSpecification.active()) > 0) {
            return;
        }

        Set<Role> roles = new HashSet<>(roleQueryService.findAll());

        Faker faker = new Faker(Locale.ENGLISH);

        String encodedPassword = passwordEncoder.encode("123456");

        Set<Role> employeeRoles = getRoles(roles, UserRole.ROLE_EMPLOYER);
        Set<Role> adminRole = getRoles(roles, UserRole.ROLE_ADMIN);
        Set<Role> jobSeeker = getRoles(roles, UserRole.ROLE_JOB_SEEKER);

        List<UserEntity> users = new ArrayList<UserEntity>(IntStream.range(0, 100)
                .mapToObj(i -> UserEntity.builder()
                        .fullName(faker.name().fullName())
                        .email("user" + i + "@example.com")
                        .password(encodedPassword)
                        .phone(faker.phoneNumber().cellPhone())
                        .profileImage(faker.avatar().image())
                        .roles(i % 2 == 0 ? employeeRoles : jobSeeker)
                        .emailVerified(true)
                        .build())
                .toList());

        UserEntity defaultUsers = UserEntity.builder()
                .fullName(faker.name().fullName())
                .email("default@gmail.com")
                .password(encodedPassword)
                .phone(faker.phoneNumber().cellPhone())
                .profileImage(faker.avatar().image())
                .roles(employeeRoles)
                .emailVerified(true)
                .build();

        defaultUsers.setId(UUID.fromString("01a2674a-9054-764d-b23d-24cf9a59717f"));

        users.add(defaultUsers);

        users.add(UserEntity.builder()
                .fullName("Administrator")
                .email("admin@gmail.com")
                .password(passwordEncoder.encode("admin"))
                .roles(adminRole)
                .emailVerified(true)
                .build());

        userRepository.addAll(users);
    }

    private Set<Role> getRoles(Collection<Role> roleList, UserRole userRole) {
        return roleList.stream().filter(r -> userRole.equals(r.getName())).collect(Collectors.toSet());
    }
}
