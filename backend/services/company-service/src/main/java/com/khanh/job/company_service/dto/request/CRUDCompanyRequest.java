package com.khanh.job.company_service.dto.request;

import com.khanh.job.domain.enums.company.CompanySize;
import com.khanh.job.domain.enums.company.CompanyType;
import com.khanh.job.domain.enums.company.IndustryType;
import jakarta.validation.constraints.*;
import java.util.List;
import lombok.*;
import org.hibernate.validator.constraints.URL;
import org.jspecify.annotations.Nullable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CRUDCompanyRequest {
    @NotBlank private String name;

    private String tagline;

    private String description;

    @URL
    private String logoUrl;

    @URL
    private String coverImageUrl;

    private String website;

    @Email @Nullable private String email;

    private String phone;

    @Min(value = 1800) @Max(value = 9999) private Integer foundedYear;

    @NotNull private CompanySize companySize;

    @NotNull private CompanyType companyType;

    @NotNull private IndustryType industryType;

    /**
     * Official company registration / CIN number for verification.
     */
    @Nullable private String registrationNumber;

    private List<SocialLinkRequest> socialLinks;
}
