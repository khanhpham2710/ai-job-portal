package com.khanh.job.company_service.dto.request;

import com.khanh.job.domain.enums.company.CompanySize;
import com.khanh.job.domain.enums.company.CompanyType;
import com.khanh.job.domain.enums.company.IndustryType;
import jakarta.validation.constraints.*;
import java.util.List;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CRUDCompanyRequest {
    @NotBlank private String name;

    private String tagline;

    private String description;

    private String logoUrl;
    private String coverImageUrl;

    @Pattern(regexp = "^(https?://).*", message = "Website must be a valid URL")
    private String website;

    @Email private String email;

    private String phone;

    @Min(value = 1800) @Max(value = 9999) private Integer foundedYear;

    @NotNull private CompanySize companySize;

    @NotNull private CompanyType companyType;

    @NotNull private IndustryType industryType;

    /**
     * Official company registration / CIN number for verification.
     */
    private String registrationNumber;

    private List<SocialLinkRequest> socialLinks;
}
