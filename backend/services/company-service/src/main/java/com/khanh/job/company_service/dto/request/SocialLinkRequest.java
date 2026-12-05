package com.khanh.job.company_service.dto.request;

import com.khanh.job.domain.enums.company.SocialPlatform;
import lombok.*;
import org.hibernate.validator.constraints.URL;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SocialLinkRequest {
    private SocialPlatform platform;

    @URL
    private String url;
}
