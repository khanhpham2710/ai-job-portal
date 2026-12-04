package com.khanh.job.company_service.dto.request;

import com.khanh.job.domain.enums.company.SocialPlatform;
import lombok.*;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SocialLinkRequest {
    private SocialPlatform platform;
    private String url;
}
