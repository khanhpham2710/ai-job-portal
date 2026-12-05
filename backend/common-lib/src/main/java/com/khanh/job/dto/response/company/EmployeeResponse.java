package com.khanh.job.dto.response.company;

import com.khanh.job.domain.enums.company.EmployeeRole;
import java.time.LocalDate;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
public class EmployeeResponse {
    private UUID id;

    private UUID companyId;

    private LocalDate startDate;
    private LocalDate endDate;

    private EmployeeRole employeeRole;
}
