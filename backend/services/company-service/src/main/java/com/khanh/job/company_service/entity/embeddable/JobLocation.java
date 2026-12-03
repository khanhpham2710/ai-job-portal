package com.khanh.job.company_service.entity.embeddable;

import jakarta.persistence.Embeddable;
import lombok.*;
import org.jspecify.annotations.Nullable;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobLocation {

    private @Nullable String address;
    private @Nullable String city;
    private @Nullable String country;
    private @Nullable String state;
    private @Nullable String zipCode;
}

