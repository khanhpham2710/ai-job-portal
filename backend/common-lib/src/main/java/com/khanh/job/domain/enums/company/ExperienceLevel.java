package com.khanh.job.domain.enums.company;

import lombok.Getter;
import lombok.NonNull;

@Getter
public enum ExperienceLevel {

    ENTRY_LEVEL("0-1 years"),
    JUNIOR("1-3 years"),
    MID_LEVEL("3-5 years"),
    SENIOR("5-8 years"),
    LEAD("8+ years"),
    EXECUTIVE("Executive / Strategic Leadership");

    @NonNull
    private final String description;

    ExperienceLevel(@NonNull String description) {
        this.description = description;
    }
}