package com.khanh.job.dto.response.company;

import com.khanh.job.domain.enums.company.SocialPlatform;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.jspecify.annotations.Nullable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SocialLinkResponse {
    private @Nullable SocialPlatform platform;
    private @Nullable String url;
}
