package com.khanh.job.dto.response.ai;

import java.util.List;
import lombok.Data;
import org.jspecify.annotations.Nullable;

@Data
public class ScreeningScoreResponse {

    private int score;
    private int skillsMatchScore;
    private int experienceMatchScore;
    private int educationMatchScore;
    private @Nullable List<String> matchedSkills;
    private @Nullable List<String> missingSkills;
    private @Nullable List<String> strengths;
    private @Nullable List<String> concerns;
    private @Nullable String summary;

    public static final String DEFAULT_RESPONSE = """
            {
                "score": 85,
                "skillsMatchScore": 90,
                "experienceMatchScore": 80,
                "educationMatchScore": 75,
                "matchedSkills": ["skill1", "skill2"],
                "missingSkills": ["skill3"],
                "strengths": ["strength1", "strength2"],
                "concerns": ["concern1"],
                "summary": "2-3 sentence honest assessment of this candidate's fit"
            }
            """;
}
