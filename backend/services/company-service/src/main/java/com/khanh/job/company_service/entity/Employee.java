package com.khanh.job.company_service.entity;

import com.khanh.job.domain.BaseEntity;
import com.khanh.job.domain.enums.company.EmployeeRole;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = Employee.TABLE)
public class Employee extends BaseEntity {
    public static final String TABLE = "employees";

    @Column(nullable = false, updatable = false)
    private UUID userId;

    private LocalDate startDate;

    private LocalDate endDate;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private EmployeeRole employeeType = EmployeeRole.EMPLOYEE;

    @ManyToOne
    @JoinColumn(name = "company_id", nullable = false)
    private CompanyEntity company;
}
