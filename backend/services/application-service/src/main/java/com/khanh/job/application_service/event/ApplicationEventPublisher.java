package com.khanh.job.application_service.event;

import com.khanh.job.application_service.client.CompanyClient;
import com.khanh.job.application_service.client.UserClient;
import com.khanh.job.application_service.entity.Application;
import com.khanh.job.common.MessageConstant;
import com.khanh.job.domain.enums.application.ApplicationStatus;
import com.khanh.job.dto.response.BaseResponse;
import com.khanh.job.dto.response.company.CompanyResponse;
import com.khanh.job.dto.response.company.JobResponse;
import com.khanh.job.dto.response.user.UserResponse;
import com.khanh.job.event.ApplicationEvent;
import com.khanh.job.event.ApplicationEvent.ApplicationStatusChangedEvent;
import com.khanh.job.exception.ValidationException;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Slf4j
@Component
@RequiredArgsConstructor
public class ApplicationEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final UserClient userClient;
    private final CompanyClient companyClient;

    public void publishStatusChange(
            Application app, ApplicationStatus oldStatus, ApplicationStatus newStatus, String note) {
        try {
            BaseResponse<UserResponse> candidateResponse = userClient.getUserById(app.getCandidateId());

            BaseResponse<JobResponse> jobResponse = companyClient.getJobById(app.getJobId());

            if (!candidateResponse.isSuccess() || candidateResponse.result() == null) {
                throw new ValidationException(MessageConstant.ERROR_USER_NOT_FOUND);
            }

            if (!jobResponse.isSuccess() || jobResponse.result() == null) {
                throw new ValidationException(MessageConstant.ERROR_JOB_NOT_FOUND);
            }

            UserResponse candidate = candidateResponse.result();
            JobResponse job = jobResponse.result();

            CompanyResponse company = job.getCompany();

            if (company == null || !StringUtils.hasText(company.getName())) {
                throw new ValidationException(MessageConstant.ERROR_COMPANY_NOT_FOUND);
            }

            if (!StringUtils.hasText(job.getTitle())) {
                throw new ValidationException(MessageConstant.ERROR_JOB_NOT_FOUND);
            }

            ApplicationStatusChangedEvent event = ApplicationStatusChangedEvent.builder()
                    .applicationId(app.getId())
                    .candidateId(app.getCandidateId())
                    .candidateEmail(candidate.getEmail())
                    .candidateName(candidate.getFullName())
                    .oldStatus(oldStatus)
                    .newStatus(newStatus)
                    .note(note)
                    .jobTitle(job.getTitle())
                    .companyName(company.getName())
                    .changedAt(LocalDateTime.now())
                    .build();

            kafkaTemplate.send(ApplicationEvent.TOPIC, String.valueOf(app.getId()), event);

        } catch (Exception e) {
            log.error("Failed to publish application status change. ApplicationId: {}", app.getId(), e);
        }
    }
}
