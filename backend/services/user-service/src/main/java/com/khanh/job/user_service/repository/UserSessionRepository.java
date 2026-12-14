package com.khanh.job.user_service.repository;

import com.khanh.job.user_service.entity.UserSession;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface UserSessionRepository
        extends JpaRepository<UserSession, UUID>, JpaSpecificationExecutor<UserSession> {}
