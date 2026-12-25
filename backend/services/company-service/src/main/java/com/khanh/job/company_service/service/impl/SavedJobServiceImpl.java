package com.khanh.job.company_service.service.impl;

import com.khanh.job.common.MessageConstant;
import com.khanh.job.company_service.dto.request.SaveJobRequest;
import com.khanh.job.company_service.entity.JobEntity;
import com.khanh.job.company_service.entity.SavedJob;
import com.khanh.job.company_service.mapper.PreferenceMapper;
import com.khanh.job.company_service.repository.SavedJobRepository;
import com.khanh.job.company_service.service.JobQueryService;
import com.khanh.job.company_service.service.SavedJobQueryService;
import com.khanh.job.company_service.service.SavedJobService;
import com.khanh.job.dto.response.company.SavedJobResponse;
import com.khanh.job.exception.NotFoundException;
import com.khanh.job.exception.ValidationException;
import com.khanh.job.utils.CurrentUser;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SavedJobServiceImpl implements SavedJobService {
    private final SavedJobRepository savedJobRepository;

    private final SavedJobQueryService savedJobQueryService;
    private final JobQueryService jobQueryService;

    private final PreferenceMapper preferenceMapper;

    @Override
    public SavedJobResponse saveJob(SaveJobRequest req) {
        UUID candidateId = CurrentUser.getLoginUser().userId();

        Optional<SavedJob> savedJob = savedJobQueryService.getByCandidateIdAndJobId(candidateId, req.getJobId());

        SavedJob entity;

        if (savedJob.isPresent()) {
            entity = savedJob.get();

            if (entity.isActive()) {
                throw new ValidationException("You have already saved this job");
            } else {
                entity.setActive(true);
            }
        } else {
            JobEntity jobEntity = jobQueryService
                    .findById(req.getJobId())
                    .orElseThrow(() -> new NotFoundException(MessageConstant.ERROR_JOB_NOT_FOUND));

            entity = savedJobRepository.add(
                    SavedJob.builder().candidateId(candidateId).job(jobEntity).build());
        }

        return preferenceMapper.toResponse(entity);
    }

    @Override
    @Transactional
    public void unsaveJob(UUID savedJobId) {
        SavedJob savedJob = savedJobRepository
                .findOneActive(savedJobId)
                .orElseThrow(() -> new NotFoundException(MessageConstant.ERROR_JOB_NOT_FOUND));

        UUID candidateId = CurrentUser.getLoginUser().userId();

        if (!savedJob.getCandidateId().equals(candidateId)) {
            throw new ValidationException("Job belong to the candidate");
        }

        savedJob.setActive(false);
    }

    @Override
    public List<SavedJobResponse> getSavedJob() {
        UUID candidateId = CurrentUser.getLoginUser().userId();

        return savedJobQueryService.getByCandidateId(candidateId).stream()
                .map(preferenceMapper::toResponse)
                .toList();
    }

    @Override
    public boolean isSaved(UUID jobId) {
        UUID candidateId = CurrentUser.getLoginUser().userId();

        Optional<SavedJob> savedJob = savedJobQueryService.getByCandidateIdAndJobId(candidateId, jobId);

        return savedJob.isPresent() && savedJob.get().isActive();
    }
}
