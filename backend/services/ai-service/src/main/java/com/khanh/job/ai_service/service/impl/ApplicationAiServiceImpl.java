package com.khanh.job.ai_service.service.impl;

import com.khanh.job.ai_service.client.GeminiClient;
import com.khanh.job.ai_service.dto.AITextResponse;
import com.khanh.job.ai_service.service.ApplicationAiService;
import com.khanh.job.dto.request.CoverLetterRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ApplicationAiServiceImpl implements ApplicationAiService {
    private final GeminiClient geminiClient;

    private static final String system_prompt = """
             You are a senior technical recruiter and career coach with 15+ years of experience in the tech industry.
            You specialize in candidate evaluation, cover letter writing, skills gap analysis, and career development.
            Always provide objective, fair, and actionable assessments based only on the information provided.
            When asked for JSON, respond ONLY with valid JSON — no explanation, no markdown fences.
            """;

    @Override
    public AITextResponse generateCoverLetter(CoverLetterRequest request) throws Exception {

        String skills =
                request.getCandidateSkills() != null ? String.join(", ", request.getCandidateSkills()) : "Not Provided";
        String experience = request.getCandidateExperience() != null
                ? String.join(", ", request.getCandidateExperience())
                : "Not Provided";

        String prompt = """
                Write a compelling, personalized cover letter.

                Position: %s
                Job Description: %s
                Target Company: %s

                Candidate Profile:
                - Name: %s
                - Professional Summary: %s
                - Key Skills: %s
                - Relevant Experience: %s

                Write a 3-paragraph cover letter:
                Paragraph 1 (Opening): Express specific enthusiasm for this exact role and company. Mention 1 specific thing about the role that excites you.
                Paragraph 2 (Body): Connect 2-3 of the candidate's strongest experiences/skills directly to the job requirements. Be specific with examples.
                Paragraph 3 (Closing): Confident call to action. Express eagerness to discuss further.

                Rules:
                - Write as the candidate (first person)
                - Be specific — avoid generic statements
                - Maximum 300 words
                - Professional but warm tone
                - Do NOT use placeholders like [Company Name] — use the actual company name or say "your team"
                - Do NOT include subject line or date
                """.formatted(
                request.getJobTitle(),
                request.getJobDescription() != null ? request.getJobDescription() : "Not provided",
                request.getTargetCompanyName() != null ? request.getTargetCompanyName() : "your organization",
                request.getCandidateName(),
                request.getCandidateSummary() != null ? request.getCandidateSummary() : "Experienced Professional",
                skills,
                experience);

        return AITextResponse.builder()
                .content(geminiClient.generateText(system_prompt, prompt))
                .build();
    }
}
