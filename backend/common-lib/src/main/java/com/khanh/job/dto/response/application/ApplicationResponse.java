package com.khanh.job.dto.response.application;

import com.khanh.job.dto.response.company.BaseCompanyResponse;
import com.khanh.job.dto.response.company.BaseJobResponse;
import com.khanh.job.dto.response.user.UserResponse;
import lombok.*;
import org.jspecify.annotations.Nullable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationResponse extends BaseApplicationResponse {
    private @Nullable UserResponse candidate;

    private @Nullable BaseJobResponse job;
    private @Nullable BaseCompanyResponse company;
}
