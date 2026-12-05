package com.khanh.job.company_service.mapper;

import com.khanh.job.company_service.dto.request.SocialLinkRequest;
import com.khanh.job.company_service.entity.CompanyEntity;
import com.khanh.job.company_service.entity.SocialLink;
import com.khanh.job.config.GlobalMapperConfig;
import com.khanh.job.dto.response.company.BaseCompanyResponse;
import com.khanh.job.dto.response.company.CompanyResponse;
import com.khanh.job.dto.response.company.SocialLinkResponse;
import java.util.List;
import java.util.Set;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class)
public interface CompanyMapper {
    BaseCompanyResponse toBaseResponse(@NonNull CompanyEntity company);

    CompanyResponse toResponse(@NonNull CompanyEntity company, @Nullable List<SocialLinkResponse> socialLinks);

    SocialLinkResponse toResponse(@NonNull SocialLink socialLink);

    SocialLink toEntity(@NonNull SocialLinkRequest request);

    List<SocialLinkResponse> toResponses(@NonNull List<SocialLink> socialLinks);

    Set<SocialLink> toEntities(@NonNull List<SocialLinkRequest> socialLinks);
}
