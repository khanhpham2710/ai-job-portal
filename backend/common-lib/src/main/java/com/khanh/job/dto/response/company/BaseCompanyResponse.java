package com.khanh.job.dto.response.company;

import com.khanh.job.domain.enums.company.CompanySize;
import com.khanh.job.domain.enums.company.CompanyStatus;
import com.khanh.job.domain.enums.company.CompanyType;
import com.khanh.job.domain.enums.company.IndustryType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.jspecify.annotations.Nullable;

import java.time.LocalDateTime;
import java.util.UUID;

@NoArgsConstructor
@Getter
@Setter
public class BaseCompanyResponse {
    private @Nullable UUID id;
    private @Nullable String name;
    private @Nullable String tagline;
    private @Nullable String description;
    private @Nullable String logoUrl;
    private @Nullable String coverImageUrl;
    private @Nullable String website;
    private @Nullable String email;
    private @Nullable String phone;
    private @Nullable Integer foundedYear;

    private @Nullable CompanySize companySize;
    private @Nullable CompanyType companyType;
    private @Nullable IndustryType industryType;
    private @Nullable CompanyStatus status;

    private @Nullable UUID ownerId;

    private @Nullable LocalDateTime createdAt;
    private @Nullable LocalDateTime updatedAt;

    private @Nullable Boolean isActive;
    private @Nullable Boolean isDeleted;
    private @Nullable String companyName;
}