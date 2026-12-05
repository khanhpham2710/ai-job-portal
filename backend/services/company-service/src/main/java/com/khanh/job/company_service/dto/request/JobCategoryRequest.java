package com.khanh.job.company_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import lombok.*;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobCategoryRequest {

    @NotBlank(message = "category name is required") private @NonNull String name;

    @Size(max = 500, message = "Description must not exceed 500 characters") private String description;

    private String iconUrl;

    /**
     * Set to make this a sub-category; null means root-level.
     */
    private @Nullable UUID parentId;
}
