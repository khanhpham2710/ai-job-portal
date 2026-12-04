package com.khanh.job.dto.response.company;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.jspecify.annotations.Nullable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CompanyResponse extends BaseCompanyResponse {
    private @Nullable List<SocialLinkResponse> socialLinks;
}
