package com.khanh.job.company_service.entity.embeddable;

import jakarta.persistence.Embeddable;
import java.math.BigDecimal;
import lombok.*;
import org.jspecify.annotations.Nullable;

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
