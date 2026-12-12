package com.khanh.job.company_service.config;

import com.github.javafaker.Faker;
import com.khanh.job.company_service.entity.CompanyEntity;
import com.khanh.job.company_service.entity.JobEntity;
import com.khanh.job.company_service.entity.embeddable.SalaryRange;
import com.khanh.job.company_service.repository.CompanyRepository;
import com.khanh.job.company_service.repository.JobRepository;
import com.khanh.job.domain.enums.company.*;
import com.khanh.job.domain.enums.user.JobType;
import com.khanh.job.utils.BaseSpecification;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {
    private final CompanyRepository companyRepository;
    private final JobRepository jobRepository;

    @Override
    @Transactional
    public void run(String... args) {

        if (companyRepository.count(BaseSpecification.active()) > 0) {
            return;
        }

        Faker faker = new Faker(Locale.ENGLISH);
        Random r = new Random();

        List<CompanyEntity> companies = new ArrayList<>(IntStream.range(0, 5)
                .mapToObj(i -> {
                    int companySizeIndex = r.nextInt(CompanySize.values().length);
                    int companyTypeIndex = r.nextInt(CompanyType.values().length);
                    int industryType = r.nextInt(IndustryType.values().length);

                    return CompanyEntity.builder()
                            .name(faker.company().name())
                            .email(faker.internet().safeEmailAddress())
                            .companySize(CompanySize.values()[companySizeIndex])
                            .phone(faker.phoneNumber().phoneNumber())
                            .companyType(CompanyType.values()[companyTypeIndex])
                            .coverImageUrl(faker.company().logo())
                            .description(faker.company().catchPhrase())
                            .logoUrl(faker.company().logo())
                            .website(faker.company().url())
                            .industryType(IndustryType.values()[industryType])
                            .ownerId(UUID.randomUUID())
                            .isVerified(true)
                            .status(CompanyStatus.ACTIVE)
                            .ownerId(UUID.fromString("01a2674a-9054-764d-b23d-24cf9a59717f"))
                            .build();
                })
                .toList());

        companyRepository.addAll(companies);

        List<JobEntity> jobs = new ArrayList<>(IntStream.range(0, 5)
                .mapToObj(i -> {
                    var job = faker.job();
                    CompanyEntity company = companies.get(r.nextInt(companies.size()));
                    int jobTypeIndex = r.nextInt(JobType.values().length);
                    int workModeIndex = r.nextInt(WorkMode.values().length);
                    int experienceLevelIndex = r.nextInt(ExperienceLevel.values().length);

                    return JobEntity.builder()
                            .title(job.title())
                            .requirements(job.keySkills())
                            .description(job.field() + job.position() + job.seniority())
                            .company(company)
                            .salaryRange(new SalaryRange(BigDecimal.valueOf(i * 1000L), BigDecimal.valueOf(i * 5000L)))
                            .jobType(JobType.values()[jobTypeIndex])
                            .workMode(WorkMode.values()[workModeIndex])
                            .experienceLevel(ExperienceLevel.values()[experienceLevelIndex])
                            .status(JobStatus.OPEN)
                            .openings(i + 1)
                            .publishedAt(LocalDateTime.now())
                            .build();
                })
                .toList());

        jobRepository.addAll(jobs);
    }
}
