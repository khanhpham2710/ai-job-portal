package com.khanh.job.utils.repository;

import com.khanh.job.domain.BaseEntity;
import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.NoRepositoryBean;
import org.springframework.data.repository.Repository;
import org.springframework.transaction.annotation.Transactional;

@NoRepositoryBean
public interface BaseRepository<T extends BaseEntity> extends Repository<T, UUID>, JpaSpecificationExecutor<T> {
    List<T> findAllActive();

    List<T> findAllActive(Sort sort);

    Page<T> findAllActive(Pageable pageable);

    List<T> findAllActive(Specification<T> spec);

    List<T> findAllActive(Specification<T> spec, Sort sort);

    Page<T> findAllActive(Specification<T> spec, Pageable pageable);

    List<T> findAllActive(Specification<T> spec, String... attributePaths);

    List<T> findAllActiveByIds(Iterable<UUID> ids);

    Optional<T> findOneActive(UUID id);

    Optional<T> findOneActive(Specification<T> spec);

    Optional<T> findOneActive(Specification<T> spec, String... attributePaths);

    boolean existsActive(UUID id);

    @Transactional
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "5000"))
    Optional<T> findOneActiveForUpdate(UUID id);

    @Transactional
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "5000"))
    Optional<T> findOneActiveForUpdate(Specification<T> spec);

    @Transactional
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "5000"))
    List<T> findActiveForUpdate(Specification<T> spec);

    List<T> findAllDeleted();

    List<T> findAllDeleted(Sort sort);

    Page<T> findAllDeleted(Pageable pageable);

    List<T> findAllDeletedById(Iterable<UUID> ids);

    Optional<T> findDeletedById(UUID id);

    long countDeleted();

    boolean existsDeletedById(UUID id);

    void softDelete(T entity);

    int softDeleteAll(Iterable<T> entities);

    void scheduleSoftDeleteById(UUID id, Instant at);

    void hardDelete(T entity);

    void hardDeleteById(UUID id);

    void restoreById(UUID id);

    /** Trả về số bản ghi thực sự được khôi phục. Cũng huỷ luôn lịch xóa hẹn giờ. */
    int restoreAllById(Iterable<UUID> ids);

    T add(T entity);

    List<T> addAll(Iterable<T> entities);

    T update(T entity);

    List<T> updateAll(Iterable<T> entities);
}
