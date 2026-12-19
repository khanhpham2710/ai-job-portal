package com.khanh.job.application_service.client;

import com.khanh.job.common.ServiceNames;
import com.khanh.job.dto.response.BaseResponse;
import com.khanh.job.dto.response.company.BaseCompanyResponse;
import com.khanh.job.dto.response.company.CompanyResponse;
import com.khanh.job.dto.response.company.JobResponse;
import java.util.UUID;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = ServiceNames.COMPANY_SERVICE)
public interface CompanyClient {
    @GetMapping("/companies/{id}")
    BaseResponse<CompanyResponse> getCompanyById(@PathVariable UUID id);

    @GetMapping("/companies/my")
    BaseResponse<BaseCompanyResponse> getMyCompany();

    @GetMapping("/jobs/{id}")
    BaseResponse<JobResponse> getJobById(@PathVariable UUID id);
}
