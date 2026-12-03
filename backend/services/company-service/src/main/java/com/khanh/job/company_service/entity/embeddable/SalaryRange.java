package com.khanh.job.company_service.entity.embeddable;

import jakarta.persistence.Embeddable;
import lombok.*;
import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SalaryRange {
    private @Nullable BigDecimal minSalary;
    private @Nullable BigDecimal maxSalary;
}
