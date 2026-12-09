package com.khanh.job.company_service.entity;

import com.khanh.job.domain.BaseEntity;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = JobCategory.TABLE)
public class JobCategory extends BaseEntity {
    public static final String TABLE = "job_categories";

    @Column(nullable = false, unique = true)
    private String name;

    private String description;

    private String iconUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    private JobCategory parent;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<JobCategory> subCategories = new ArrayList<>();
}
