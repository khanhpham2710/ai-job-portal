package com.khanh.job.company_service.dto.request;

import com.khanh.job.domain.enums.company.CompanySize;
import com.khanh.job.domain.enums.company.CompanyType;
import com.khanh.job.domain.enums.company.IndustryType;
import jakarta.validation.constraints.*;
import java.util.List;
import java.util.UUID;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CRUDCompanyRequest {
  private UUID id;

  @NotBlank(message = "company name is required")
  private String name;

  private String tagline;

  private String description;

  private String logoUrl;
  private String coverImageUrl;

  @Pattern(regexp = "^(https?://).*", message = "Website must be a valid URL")
  private String website;

  @Email(message = "Company email must be valid")
  private String email;

  private String phone;

  @Min(value = 1800, message = "Founded year seems too old")
  @Max(value = 9999, message = "Founded year is invalid")
  private Integer foundedYear;

  @NotNull(message = "Company size is required")
  private CompanySize companySize;

  @NotNull(message = "Company type is required")
  private CompanyType companyType;

  @NotNull(message = "Industry type is required")
  private IndustryType industryType;

  /** Official company registration / CIN number for verification. */
  private String registrationNumber;

  private List<SocialLinkRequest> socialLinks;
}
