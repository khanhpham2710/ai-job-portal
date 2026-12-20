package com.khanh.job.company_service.dto.request;

import com.khanh.job.domain.enums.company.EmployeeRole;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuppressWarnings("NullAway.Init")
public class CRUDEmployeesRequest {

    @Valid @NotEmpty(message = "Employee list must not be empty") private List<EmployeeRequest> list = new ArrayList<>();

    @Data
    public static class EmployeeRequest {
        @NotNull(message = "User ID is required") private UUID userId;

        private EmployeeRole employeeType = EmployeeRole.EMPLOYEE;

        private LocalDate startDate = LocalDate.now();

        private LocalDate endDate;
    }
}
