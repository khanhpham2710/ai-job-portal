package com.khanh.job.application_service.service.impl;

import com.khanh.job.application_service.client.CompanyClient;
import com.khanh.job.application_service.client.UserClient;
import com.khanh.job.application_service.dto.request.ApplicationRequest.*;
import com.khanh.job.application_service.entity.Application;
import com.khanh.job.application_service.event.ApplicationEventPublisher;
import com.khanh.job.application_service.mapper.ApplicationMapper;
import com.khanh.job.application_service.repository.ApplicationRepository;
import com.khanh.job.application_service.service.ApplicationQueryService;
import com.khanh.job.application_service.service.ApplicationScreeningService;
import com.khanh.job.application_service.service.ApplicationService;
import com.khanh.job.common.MessageConstant;
import com.khanh.job.domain.enums.application.ApplicationStatus;
import com.khanh.job.dto.response.BaseResponse;
import com.khanh.job.dto.response.application.ApplicationResponse;
import com.khanh.job.dto.response.application.BaseApplicationResponse;
import com.khanh.job.dto.response.company.JobResponse;
import com.khanh.job.dto.response.user.ResumeResponse;
import com.khanh.job.dto.response.user.UserResponse;
import com.khanh.job.exception.NotFoundException;
import com.khanh.job.exception.ValidationException;
import com.khanh.job.utils.CurrentUser;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
public class ApplicationServiceImpl implements ApplicationService {
    private final ApplicationRepository applicationRepository;
    private final CompanyClient companyClient;
    private final UserClient userClient;

    private final ApplicationQueryService applicationQueryService;

    private final ApplicationMapper applicationMapper;

    private final ApplicationScreeningService applicationScreeningService;

    private final ApplicationEventPublisher applicationEventPublisher;

    @Override
    public BaseApplicationResponse createApplication(CreateApplicationRequest req) {
        UUID candidateId = CurrentUser.getLoginUser().userId();

        if (applicationQueryService.existsByCandidateIdAndJobId(candidateId, req.getJobId())) {
            throw new ValidationException("you have already applied");
        }

        BaseResponse<JobResponse> jobResponse = companyClient.getJobById(req.getJobId());

        JobResponse job = jobResponse.result();

        if (job == null || job.getId() == null) throw new ValidationException(MessageConstant.ERROR_JOB_NOT_FOUND);

        UUID jobId = job.getId();

        BaseResponse<ResumeResponse> response = null;

        if (req.getResumeId() != null) {
            response = userClient.getResumeById(req.getResumeId());
        } else {
            response = userClient.getDefaultResumeByUserId();
        }

        ResumeResponse resume = response.result();

        if (resume == null) {
            throw new NotFoundException(MessageConstant.ERROR_RESUME_NOT_FOUND);
        }

        if (!candidateId.equals(resume.getCandidateId())) {
            throw new ValidationException(MessageConstant.ERROR_RESUME_NOT_BELONG);
        }

        UUID resumeId = resume.getId();

        if (resumeId == null) throw new NotFoundException(MessageConstant.ERROR_RESUME_NOT_FOUND);

        Application application = Application.builder()
                .availableFrom(req.getAvailableFrom())
                .coverLetter(req.getCoverLetter())
                .expectedSalary(req.getExpectedSalary())
                .resumeId(resumeId)
                .candidateId(candidateId)
                .jobId(req.getJobId())
                .build();

        Application savedApplication = applicationRepository.add(application);

        applicationScreeningService.screenAsync(savedApplication.getId(), job, resume);

        return applicationMapper.toBaseResponse(savedApplication);
    }

    public String rescore(UUID applicationId) {
        Application application = getApplicationEntity(applicationId);

        applicationScreeningService.rescore(application);

        return "Application is being rescored";
    }

    @Override
    public ApplicationResponse getApplicationById(UUID id) {
        Application application = getApplicationEntity(id);

        ApplicationResponse response = new ApplicationResponse();

        UserResponse candidate =
                userClient.getUserById(application.getCandidateId()).result();
        JobResponse jobResponse =
                companyClient.getJobById(application.getJobId()).result();

        if (jobResponse != null) {
            response.setJob(jobResponse);
            response.setCompany(jobResponse.getCompany());
        }

        response.setCandidate(candidate);

        return response;
    }

    @Override
    public List<BaseApplicationResponse> getMyApplications() {
        UUID candidateId = CurrentUser.getLoginUser().userId();

        return applicationQueryService.findByCandidateId(candidateId).stream()
                .map(applicationMapper::toBaseResponse)
                .toList();
    }

    @Override
    public List<BaseApplicationResponse> getApplicationsForJob(UUID jobId) {
        return applicationQueryService.findByJobId(jobId).stream()
                .map(applicationMapper::toBaseResponse)
                .toList();
    }

    //    @Override
    //    public List<BaseApplicationResponse> getApplicationsForCompany(CompanyApplicationFilterRequest filter) {
    //        Long companyId = companyClient.getMyCompany(userId).getId();
    //        Sort sort = buildSort(filter.getSortBy());
    //
    //
    //        return applicationRepository.findAll(
    //                        ApplicationSpecification.forCompanyWithFilters(
    //                                companyId,
    //                                filter.getJobId(),
    //                                filter.getStatus(),
    //                                filter.getIsStarred(),
    //                                filter.getAiShortListStatus(),
    //                                filter.getMinAiScore()
    //                        ), sort)
    //                .stream().map(
    //                        this::buildFullResponse
    //                ).toList();
    //        return List.of();
    //    }

    @Override
    @Transactional
    public void updateStatus(UUID applicationId, ApplicationStatus status) {
        Application application = getApplicationEntity(applicationId);

        ApplicationStatus oldStatus = application.getStatus();

        if (status == ApplicationStatus.WITHDRAWN) {
            throw new ValidationException("can not withdrawn");
        }

        if (oldStatus == ApplicationStatus.WITHDRAWN) {
            throw new ValidationException("candidate have already withdrawn");
        }

        applicationEventPublisher.publishStatusChange(
                application, oldStatus, status, "your application status get changed");

        application.setStatus(status);
    }

    @Override
    @Transactional
    public void withdraw(UUID applicationId, WithdrawApplicationRequest req) {
        Application application = getApplicationEntity(applicationId);
        assertCandidate(application);
        application.setStatus(ApplicationStatus.WITHDRAWN);
        application.setWithdrawnReason(req.getReason());
    }

    @Override
    @Transactional
    public void toggleStar(UUID applicationId) {
        Application application = getApplicationEntity(applicationId);

        application.setIsStarred(!application.getIsStarred());
    }

    @Override
    @Transactional
    public void deleteApplication(UUID applicationId) {
        Application application = getApplicationEntity(applicationId);
        assertCandidate(application);
        applicationRepository.softDelete(application);
    }

    public Application getApplicationEntity(UUID id) {
        return applicationQueryService.findById(id).orElseThrow(() -> new NotFoundException("application not found"));
    }

    private void assertCandidate(Application application, UUID candidateId) {
        if (!application.getCandidateId().equals(candidateId)) {
            throw new IllegalAccessError("you are not the owner of this application");
        }
    }

    private void assertCandidate(Application application) {
        UUID candidateId = CurrentUser.getLoginUser().userId();

        assertCandidate(application, candidateId);
    }

    //    private Sort buildSort(String sortBy) {
    //        if ("AI_SCORE_DESC".equals(sortBy)) {
    //            return Sort.by(Sort.Order.desc("aiScore").with(Sort.NullHandling.NULLS_LAST));
    //        } else if ("AI_SCORE_ASC".equals(sortBy)) {
    //            return Sort.by(Sort.Order.asc("aiScore").with(Sort.NullHandling.NULLS_LAST));
    //        }
    //        return Sort.by(Sort.Direction.DESC, "appliedAt");
    //    }
}
