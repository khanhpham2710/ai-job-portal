package com.khanh.job.application_service.client;

import com.khanh.job.dto.response.BaseResponse;
import com.khanh.job.dto.response.company.BaseCompanyResponse;
import com.khanh.job.dto.response.company.CompanyResponse;
import com.khanh.job.dto.response.company.JobResponse;
import java.util.UUID;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;

public interface CompanyClient {
    @GetExchange("/companies/{id}")
    BaseResponse<CompanyResponse> getCompanyById(@PathVariable UUID id);

    @GetExchange("/companies/my")
    BaseResponse<BaseCompanyResponse> getMyCompany();

    @GetExchange("/jobs/{id}")
    BaseResponse<JobResponse> getJobById(@PathVariable UUID id);
}
