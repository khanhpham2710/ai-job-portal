package com.khanh.job.application_service.entity;

import com.khanh.job.domain.BaseEntity;
import jakarta.persistence.*;
import java.util.List;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.jspecify.annotations.Nullable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = ApplicationScreening.TABLE)
public class ApplicationScreening extends BaseEntity {
    public static final String TABLE = "application_screening";

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(nullable = false, updatable = false)
    private Application application;

    @Column(nullable = false)
    private Integer overallScore;

    private Integer skillsMatchScore;

    private Integer experienceMatchScore;

    private Integer educationMatchScore;

    @Column(columnDefinition = "TEXT")
    private @Nullable String summary;

    @ElementCollection(fetch = FetchType.EAGER)
    private List<String> matchedSkills;

    @ElementCollection(fetch = FetchType.EAGER)
    private List<String> missingSkills;

    @ElementCollection(fetch = FetchType.EAGER)
    private List<String> concerns;

    @ElementCollection(fetch = FetchType.EAGER)
    private List<String> strengths;

    @Builder.Default
    @ColumnDefault("1")
    private Integer screeningVersion = 1;
}
