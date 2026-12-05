package com.khanh.job.user_service.dto.request;

import lombok.*;
import org.hibernate.validator.constraints.URL;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PersonalInfoRequest {
    private String firstName;
    private String lastName;

    private String headline;

    private String email;
    private String phone;
    private String city;
    private String country;

    private String profileImage;

    @URL
    private String linkedinUrl;

    @URL
    private String githubUrl;

    @URL
    private String portfolioUrl;

    @URL
    private String websiteUrl;
}
