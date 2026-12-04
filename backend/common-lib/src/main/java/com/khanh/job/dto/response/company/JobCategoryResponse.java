package com.khanh.job.dto.response.company;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.jspecify.annotations.Nullable;

@Getter
@Setter
@AllArgsConstructor
public class JobCategoryResponse extends JobResponse {
    private UUID id;
    private String name;
    private @Nullable String description;
    private @Nullable String iconUrl;

    private @Nullable UUID parentId;
    private @Nullable String parentName;

    private @Nullable List<JobCategoryResponse> subCategories;

    private LocalDateTime createdAt;
}
