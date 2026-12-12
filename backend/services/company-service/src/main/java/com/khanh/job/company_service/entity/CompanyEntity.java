package com.khanh.job.company_service.entity;

import com.khanh.job.domain.BaseEntity;
import com.khanh.job.domain.SearchText;
import com.khanh.job.domain.enums.company.CompanySize;
import com.khanh.job.domain.enums.company.CompanyStatus;
import com.khanh.job.domain.enums.company.CompanyType;
import com.khanh.job.domain.enums.company.IndustryType;
import jakarta.persistence.*;
import java.util.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.jspecify.annotations.Nullable;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = CompanyEntity.TABLE)
public class CompanyEntity extends BaseEntity {
    public static final String TABLE = "companies";

    @Column(unique = true, nullable = false)
    private String name;

    private @Nullable String tagline;

    private @Nullable String description;

    private @Nullable String logoUrl;

    private @Nullable String coverImageUrl;
    private @Nullable String website;

    private @Nullable String email;
    private @Nullable String phone;

    private @Nullable Integer foundedYear;

    @Enumerated(EnumType.STRING)
    private @Nullable CompanySize companySize;

    @Enumerated(EnumType.STRING)
    private @Nullable CompanyType companyType;

    @Enumerated(EnumType.STRING)
    private @Nullable IndustryType industryType;

    @Enumerated(EnumType.STRING)
    private @Nullable CompanyStatus status;

    @Builder.Default
    @ColumnDefault("false")
    private boolean isVerified = false;

    @Column(unique = true)
    private @Nullable String registrationNumber;

    @Column(nullable = false)
    private UUID ownerId;

    @ElementCollection(fetch = FetchType.LAZY)
    @Builder.Default
    private Set<SocialLink> socialLinks = new HashSet<>();

    @Embedded
    private SearchText searchText;

    @OneToMany(mappedBy = "company")
    @Builder.Default
    private Set<Employee> employees = new HashSet<>();

    @Version
    @ColumnDefault("0")
    private Long version;
}
