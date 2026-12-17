package com.khanh.job.application_service.entity;

import com.khanh.job.domain.BaseEntity;
import jakarta.persistence.*;
import java.util.UUID;
import lombok.*;

@Entity
@Setter
@Getter
@Builder
@RequiredArgsConstructor
@AllArgsConstructor
@Table(name = ApplicationNote.TABLE)
public class ApplicationNote extends BaseEntity {
    public static final String TABLE = "application_notes";

    @ManyToOne
    @JoinColumn(nullable = false, updatable = false)
    private Application application;

    @Column(nullable = false)
    private UUID addedByUserId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;
}
