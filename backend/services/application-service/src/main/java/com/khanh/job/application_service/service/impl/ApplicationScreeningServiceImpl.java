package com.khanh.job.application_service.service.impl;

import com.khanh.job.application_service.client.AIClient;
import com.khanh.job.application_service.client.CompanyClient;
import com.khanh.job.application_service.client.UserClient;
import com.khanh.job.application_service.entity.Application;
import com.khanh.job.application_service.entity.ApplicationScreening;
import com.khanh.job.application_service.repository.ApplicationScreeningRepository;
import com.khanh.job.application_service.service.ApplicationQueryService;
import com.khanh.job.application_service.service.ApplicationScreeningQueryService;
import com.khanh.job.application_service.service.ApplicationScreeningService;
import com.khanh.job.common.MessageConstant;
import com.khanh.job.dto.request.ai.ScreeningScoreRequest;
import com.khanh.job.dto.response.ai.ScreeningScoreResponse;
import com.khanh.job.dto.response.company.JobResponse;
import com.khanh.job.dto.response.user.EducationResponse;
import com.khanh.job.dto.response.user.ResumeResponse;
import com.khanh.job.dto.response.user.ResumeSkillResponse;
import com.khanh.job.dto.response.user.WorkExperienceResponse;
import com.khanh.job.exception.NotFoundException;
import com.khanh.job.transaction.TransactionHandler;
import com.khanh.job.transaction.TransactionPropagation;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.function.Function;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Slf4j
@Service
public class ApplicationScreeningServiceImpl implements ApplicationScreeningService {

    private final AIClient aiClient;
    private final CompanyClient companyClient;
    private final UserClient userClient;
    private final ApplicationQueryService applicationQueryService;

    private final ApplicationScreeningQueryService applicationScreeningQueryService;
    private final ApplicationScreeningRepository applicationScreeningRepository;
    private final Executor executor;

    private final TransactionHandler transactionHandler;

    public ApplicationScreeningServiceImpl(
            AIClient aiClient,
            CompanyClient companyClient,
            UserClient userClient,
            ApplicationQueryService applicationQueryService,
            ApplicationScreeningQueryService applicationScreeningQueryService,
            ApplicationScreeningRepository applicationScreeningRepository,
            @Qualifier("screeningExecutor") Executor executor,
            TransactionHandler transactionHandler) {
        this.aiClient = aiClient;
        this.companyClient = companyClient;
        this.userClient = userClient;
        this.applicationQueryService = applicationQueryService;
        this.applicationScreeningQueryService = applicationScreeningQueryService;
        this.applicationScreeningRepository = applicationScreeningRepository;
        this.executor = executor;

        this.transactionHandler = transactionHandler;
    }

    @Override
    public CompletableFuture<Void> screenAsync(UUID applicationId, JobResponse job, ResumeResponse resume) {
        // createApplication có @Transactional: chờ nó commit rồi mới chạy nền
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    runAsync(applicationId, job, resume);
                }
            });
            return CompletableFuture.completedFuture(null);
        }
        return runAsync(applicationId, job, resume);
    }

    @Override
    public void rescore(Application application) {
        JobResponse job = companyClient.getJobById(application.getJobId()).result();
        if (job == null) throw new NotFoundException(MessageConstant.ERROR_JOB_NOT_FOUND);

        ResumeResponse resume =
                userClient.getResumeById(application.getResumeId()).result();
        if (resume == null) throw new NotFoundException(MessageConstant.ERROR_RESUME_NOT_FOUND);

        screenAsync(application.getId(), job, resume);
    }

    private CompletableFuture<Void> runAsync(UUID applicationId, JobResponse job, ResumeResponse resume) {
        try {
            return CompletableFuture.runAsync(() -> score(applicationId, job, resume), executor)
                    .exceptionally(ex -> {
                        log.error("Screening failed, applicationId={}", applicationId, ex);
                        return null;
                    });
        } catch (RejectedExecutionException e) { // queue đầy
            log.error("Screening rejected, applicationId={}", applicationId, e);
            return CompletableFuture.completedFuture(null);
        }
    }

    // Gọi AI ngoài transaction, chỉ phần lưu mới mở transaction (REQUIRES_NEW)
    private void score(UUID applicationId, JobResponse job, ResumeResponse resume) {
        long start = System.currentTimeMillis();
        try {
            ScreeningScoreResponse result = aiClient.scoreCandidate(buildRequest(job, resume));
            saveScreening(applicationId, result);
        } finally {
            log.info("AI call took {} ms", System.currentTimeMillis() - start);
        }
    }

    private void saveScreening(UUID applicationId, ScreeningScoreResponse result) {
        transactionHandler.execute(
                status -> {
                    Application application = applicationQueryService
                            .findById(applicationId)
                            .orElseThrow(() -> new NotFoundException("application not found"));

                    int version = applicationScreeningQueryService.findMaxVersion(applicationId) + 1;

                    ApplicationScreening screening = ApplicationScreening.builder()
                            .application(application)
                            .overallScore(result.getScore())
                            .skillsMatchScore(result.getSkillsMatchScore())
                            .experienceMatchScore(result.getExperienceMatchScore())
                            .educationMatchScore(result.getEducationMatchScore())
                            .summary(result.getSummary())
                            .matchedSkills(
                                    result.getMatchedSkills() != null
                                            ? result.getMatchedSkills()
                                            : Collections.emptyList())
                            .missingSkills(
                                    result.getMissingSkills() != null
                                            ? result.getMissingSkills()
                                            : Collections.emptyList())
                            .strengths(result.getStrengths() != null ? result.getStrengths() : Collections.emptyList())
                            .concerns(result.getConcerns() != null ? result.getConcerns() : Collections.emptyList())
                            .screeningVersion(version)
                            .build();

                    return applicationScreeningRepository.add(screening);
                },
                TransactionPropagation.REQUIRES_NEW);
    }

    private ScreeningScoreRequest buildRequest(JobResponse job, ResumeResponse resume) {
        return ScreeningScoreRequest.builder()
                .jobTitle(job.getTitle())
                .experienceLevel(
                        job.getExperienceLevel() != null
                                ? job.getExperienceLevel().name()
                                : null)
                .responsibilities(job.getResponsibilities())
                .candidateSummary(resume.getSummary())
                .candidateSkills(map(resume.getSkills(), ResumeSkillResponse::getSkillName))
                .candidateExperience(
                        map(resume.getWorkExperiences(), ApplicationScreeningServiceImpl::formatExperience))
                .candidateEducation(map(resume.getEducations(), ApplicationScreeningServiceImpl::formatEducation))
                .build();
    }

    private static <T, R> List<R> map(@Nullable Collection<T> source, Function<? super T, R> mapper) {
        return source == null
                ? Collections.emptyList()
                : source.stream().map(mapper).toList();
    }

    private static String formatExperience(WorkExperienceResponse w) {
        StringBuilder sb = new StringBuilder();
        if (w.getJobTitle() != null) sb.append(w.getJobTitle());
        if (w.getCompanyName() != null) sb.append(" at ").append(w.getCompanyName());
        if (w.getDescription() != null) sb.append(": ").append(w.getDescription());
        return sb.toString();
    }

    private static String formatEducation(EducationResponse e) {
        StringBuilder sb = new StringBuilder();
        if (e.getDegree() != null) sb.append(e.getDegree());
        if (e.getFieldOfStudy() != null) sb.append(" in ").append(e.getFieldOfStudy());
        if (e.getInstitutionName() != null) sb.append(" from ").append(e.getInstitutionName());
        if (e.getGrade() != null) sb.append(" (").append(e.getGrade()).append(")");
        return sb.toString();
    }
}
