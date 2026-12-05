package com.khanh.job.company_service.dto.request;

import com.khanh.job.domain.enums.company.SkillCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class JobSkillRequest {

    @NotBlank() @Size(max = 100) private String name;

    @NotNull() private SkillCategory category;
}
