package com.khanh.job.company_service.dto.request;

import com.khanh.job.domain.enums.company.EmployeeRole;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.jspecify.annotations.Nullable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CRUDEmployeesRequest {

    @Valid @NotEmpty(message = "Employee list must not be empty") private List<EmployeeRequest> list = new ArrayList<>();

    @Getter
    @AllArgsConstructor
    public static class EmployeeRequest {
        @NotNull(message = "User ID is required") private @Nullable UUID userId;

        private @Nullable EmployeeRole employeeType = EmployeeRole.EMPLOYEE;

        private @Nullable LocalDate startDate = LocalDate.now();

        private @Nullable LocalDate endDate;
    }
}
