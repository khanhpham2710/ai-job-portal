package com.khanh.job.user_service.entity;

import com.khanh.job.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = Permission.TABLE)
public class Permission extends BaseEntity {
    public static final String TABLE = "permissions";

    @Column(nullable = false, unique = true, length = 80)
    private String code;
}
