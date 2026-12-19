package com.khanh.job.user_service.dto.request;

import com.khanh.job.domain.enums.user.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import lombok.*;
import org.hibernate.validator.constraints.URL;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuppressWarnings("NullAway.Init")
public class CRUDResumeRequest {
    @NotBlank private String title;

    private ResumeTemplate template;

    private ResumeVisibility visibility;

    private Boolean isDefault;

    private String summary;

    private List<WorkExperienceRequest> workExperiences;
    private List<EducationRequest> educations;
    private List<ResumeSkillRequest> skills;
    private List<ProjectRequest> projects;
    private List<LanguageRequest> languages;

    @Data
    public static class WorkExperienceRequest {

        private UUID id;
        private String companyName;

        @URL
        private String companyLogoUrl;

        private String jobTitle;
        private JobType employmentType;
        private String location;
        private LocalDate startDate;
        private LocalDate endDate;
        private Boolean isCurrentJob;
        private String description;
        private List<String> technologies;
        private Integer displayOrder;
    }

    @Data
    public static class ResumeSkillRequest {
        private UUID id;
        private String skillName;
        private ProficiencyLevel proficiencyLevel;
        private Integer yearsOfExperience;
        private Integer displayOrder;
    }

    @Data
    public static class ProjectRequest {
        private UUID id;
        private String title;
        private String description;
        private List<String> technologies;
        private String projectUrl;
        private String sourceCodeUrl;
        private LocalDate startDate;
        private LocalDate endDate;
        private Boolean isOngoing;
        private Integer displayOrder;
    }

    @Data
    public static class PersonalInfoRequest {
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

    @Data
    public static class EducationRequest {
        private UUID id;
        private String institutionName;
        private String degree;
        private String fieldOfStudy;
        private String grade;
        private LocalDate startDate;
        private LocalDate endDate;
        private Boolean isCurrentlyStudying;
        private String description;
        private Integer displayOrder;
    }

    @Data
    public static class LanguageRequest {

        private UUID id;
        private String languageName;
        private LanguageProficiency proficiency;
        private Integer displayOrder;
    }
}
