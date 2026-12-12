package com.khanh.job.user_service.config;

import com.github.javafaker.Faker;
import com.khanh.job.domain.enums.user.UserRole;
import com.khanh.job.user_service.entity.UserEntity;
import com.khanh.job.user_service.repository.UserRepository;
import com.khanh.job.utils.BaseSpecification;
import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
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

    @Override
    @Transactional
    public void run(String... args) {

        if (userRepository.count(BaseSpecification.active()) > 0) {
            return;
        }

        Faker faker = new Faker(Locale.ENGLISH);

        String encodedPassword = passwordEncoder.encode("123456");

        List<UserEntity> users = new ArrayList<>(IntStream.range(0, 100)
                .mapToObj(i -> UserEntity.builder()
                        .fullName(faker.name().fullName())
                        .email("user" + i + "@example.com")
                        .password(encodedPassword)
                        .phone(faker.phoneNumber().cellPhone())
                        .profileImage(faker.avatar().image())
                        .role(i % 2 == 0 ? UserRole.ROLE_JOB_SEEKER : UserRole.ROLE_EMPLOYER)
                        .build())
                .toList());

        UserEntity defaultUsers = UserEntity.builder()
                .fullName(faker.name().fullName())
                .email("default@gmail.com")
                .password(encodedPassword)
                .phone(faker.phoneNumber().cellPhone())
                .profileImage(faker.avatar().image())
                .role(UserRole.ROLE_EMPLOYER)
                .build();

        defaultUsers.setId(UUID.fromString("01a2674a-9054-764d-b23d-24cf9a59717f"));

        users.add(defaultUsers);

        users.add(UserEntity.builder()
                .fullName("Administrator")
                .email("admin@gmail.com")
                .password(passwordEncoder.encode("admin"))
                .role(UserRole.ROLE_ADMIN)
                .build());

        userRepository.addAll(users);
    }
}
