package com.khanh.job.company_service.entity;

import com.khanh.job.domain.BaseEntity;
import jakarta.persistence.*;
import java.util.UUID;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = SavedJob.TABLE)
public class SavedJob extends BaseEntity {
    public static final String TABLE = "saved_jobs";

    @Column(nullable = false)
    private UUID candidateId;

    @ManyToOne
    @JoinColumn(name = "job_id", nullable = false)
    private JobEntity job;

    @ColumnDefault("true")
    @Builder.Default
    private boolean active = true;
}
