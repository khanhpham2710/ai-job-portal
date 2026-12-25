package com.khanh.job.utils.repository;

import com.khanh.job.common.AppUserPrincipal;
import com.khanh.job.domain.BaseEntity;
import com.khanh.job.domain.BaseEntity_;
import com.khanh.job.exception.DuplicateIdException;
import com.khanh.job.exception.EntityAlreadyDeletedException;
import com.khanh.job.utils.BaseSpecification;
import com.khanh.job.utils.CurrentUser;
import jakarta.persistence.*;
import jakarta.persistence.criteria.*;
import jakarta.persistence.metamodel.Attribute;
import jakarta.persistence.metamodel.SingularAttribute;
import java.time.Instant;
import java.util.*;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.support.JpaEntityInformation;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

public class BaseRepositoryImpl<T extends BaseEntity> extends SimpleJpaRepository<T, UUID>
        implements BaseRepository<T> {

    private static final int LOAD_BATCH_SIZE = 500;
    // Mỗi phần tử là một mệnh đề (id AND version) nối bằng OR, nên chunk nhỏ hơn
    private static final int VERSIONED_CHUNK_SIZE = 200;
    private static final int DEFAULT_LOCK_TIMEOUT_MS = 5_000;

    private final JpaEntityInformation<T, UUID> entityInformation;
    private final EntityManager em;
    private final @Nullable String versionAttribute;

    public BaseRepositoryImpl(JpaEntityInformation<T, UUID> entityInformation, EntityManager em) {
        super(entityInformation, em);
        this.entityInformation = entityInformation;
        this.em = em;
        this.versionAttribute = resolveVersionAttribute(entityInformation.getJavaType());
    }

    // ---------- Đọc bản ghi còn hiệu lực ----------

    @Override
    public List<T> findAllActive() {
        return findAll(BaseSpecification.active());
    }

    @Override
    public List<T> findAllActive(Sort sort) {
        return findAll(BaseSpecification.active(), sort);
    }

    @Override
    public Page<T> findAllActive(Pageable pageable) {
        return findAll(BaseSpecification.active(), pageable);
    }

    @Override
    public List<T> findAllActive(Specification<T> spec) {
        return findAll(spec.and(BaseSpecification.active()));
    }

    @Override
    public List<T> findAllActive(Specification<T> spec, Sort sort) {
        return findAll(spec.and(BaseSpecification.active()), sort);
    }

    @Override
    public Page<T> findAllActive(Specification<T> spec, Pageable pageable) {
        return findAll(spec.and(BaseSpecification.active()), pageable);
    }

    @Override
    public List<T> findAllActive(Specification<T> spec, String... attributePaths) {
        TypedQuery<T> typedQuery = getQueryFromAttributePaths(spec, attributePaths);

        return typedQuery.getResultList();
    }

    private TypedQuery<T> getQueryFromAttributePaths(Specification<T> spec, String... attributePaths) {
        CriteriaBuilder cb = em.getCriteriaBuilder();

        CriteriaQuery<T> query = cb.createQuery(getDomainClass());

        Root<T> root = query.from(getDomainClass());

        Predicate predicate = spec.and(BaseSpecification.active()).toPredicate(root, query, cb);

        query.select(root).where(predicate);

        EntityGraph<T> graph = em.createEntityGraph(getDomainClass());

        for (String path : attributePaths) {
            addAttributePath(graph, path);
        }

        TypedQuery<T> typedQuery = em.createQuery(query);

        typedQuery.setHint("jakarta.persistence.fetchgraph", graph);

        return typedQuery;
    }

    @Override
    public List<T> findAllActiveByIds(Iterable<UUID> ids) {
        List<UUID> idList = toList(ids);

        return idList.isEmpty()
                ? List.of()
                : findAll(BaseSpecification.<T>byIds(idList).and(BaseSpecification.active()));
    }

    @Override
    public Optional<T> findOneActive(UUID id) {
        Assert.notNull(id, "The given id must not be null!");

        return findOne(BaseSpecification.<T>byIds(List.of(id)).and(BaseSpecification.active()));
    }

    @Override
    public Optional<T> findOneActive(Specification<T> spec) {
        return findOne(spec.and(BaseSpecification.active()));
    }

    @Override
    public Optional<T> findOneActive(Specification<T> spec, String... attributePaths) {
        TypedQuery<T> typedQuery = getQueryFromAttributePaths(spec, attributePaths);

        return typedQuery.getResultStream().findFirst();
    }

    private void addAttributePath(EntityGraph<?> graph, String path) {

        String[] parts = path.split("\\.");

        if (parts.length == 1) {
            graph.addAttributeNodes(parts[0]);
            return;
        }

        Subgraph<?> current = graph.addSubgraph(parts[0]);

        for (int i = 1; i < parts.length; i++) {

            if (i == parts.length - 1) {
                current.addAttributeNodes(parts[i]);
            } else {
                current = current.addSubgraph(parts[i]);
            }
        }
    }

    @Override
    public boolean existsActive(UUID id) {
        return findOneActive(id).isPresent();
    }

    // ---------- Pessimistic lock ----------

    @Override
    public Optional<T> findOneActiveForUpdate(UUID id) {
        return findOneActive(id);
    }

    @Override
    public Optional<T> findOneActiveForUpdate(Specification<T> spec) {
        return findOneActive(spec);
    }

    @Override
    public List<T> findActiveForUpdate(Specification<T> spec) {
        return findAllActive(spec);
    }

    // ---------- Đọc bản ghi đã xóa ----------

    @Override
    public List<T> findAllDeleted() {
        return findAll(BaseSpecification.deleted());
    }

    @Override
    public List<T> findAllDeleted(Sort sort) {
        return findAll(BaseSpecification.deleted(), sort);
    }

    @Override
    public Page<T> findAllDeleted(Pageable pageable) {
        return findAll(BaseSpecification.deleted(), pageable);
    }

    @Override
    public List<T> findAllDeletedById(Iterable<UUID> ids) {
        List<UUID> idList = toList(ids);

        return idList.isEmpty()
                ? List.of()
                : findAll(BaseSpecification.<T>byIds(idList).and(BaseSpecification.deleted()));
    }

    @Override
    public Optional<T> findDeletedById(UUID id) {
        Assert.notNull(id, "The given id must not be null!");

        return findOne(BaseSpecification.<T>byIds(List.of(id)).and(BaseSpecification.deleted()));
    }

    @Override
    public long countDeleted() {
        return count(BaseSpecification.deleted());
    }

    @Override
    public boolean existsDeletedById(UUID id) {
        return findDeletedById(id).isPresent();
    }

    // ---------- Xóa mềm ----------
    /**
     * Xóa theo entity. Có version thì so version.
     * Không tồn tại -> EmptyResultDataAccessException, đã xóa -> EntityAlreadyDeletedException,
     * lệch version -> ObjectOptimisticLockingFailureException.
     */
    @Override
    @Transactional
    public void softDelete(T entity) {
        Assert.notNull(entity, "The entity must not be null!");

        softDeleteEntities(List.of(entity), Instant.now());
    }

    /** Giống softDelete(T) nhưng cho nhiều entity; ném lỗi ở entity đầu tiên có vấn đề. */
    @Override
    @Transactional
    public int softDeleteAll(Iterable<T> entities) {
        return softDeleteEntities(entities, Instant.now());
    }

    @Override
    @Transactional
    public void scheduleSoftDeleteById(UUID id, Instant at) {
        Assert.notNull(id, "The given id must not be null!");
        Assert.notNull(at, "The given instant must not be null!");

        if (changeDeletedAt(List.of(id), at, BaseSpecification.active()) == 0) {
            throwNotActive(id);
        }
    }

    // ---------- Xóa cứng ----------

    @Override
    @Transactional
    public void hardDelete(T entity) {
        Assert.notNull(entity, "The entity must not be null!");

        em.remove(em.contains(entity) ? entity : em.merge(entity));
    }

    @Override
    @Transactional
    public void hardDeleteById(UUID id) {
        Assert.notNull(id, "The given id must not be null!");

        findById(id).ifPresent(this::hardDelete);
    }

    // ---------- Khôi phục ----------

    @Override
    @Transactional
    public void restoreById(UUID id) {
        Assert.notNull(id, "The given id must not be null!");

        // 0 dòng nghĩa là không tồn tại hoặc chưa bị xóa, không liên quan đến version
        if (changeDeletedAt(List.of(id), null, BaseSpecification.hasDeletedAt()) == 0) {
            throw notFound("deleted entity", id);
        }
    }

    @Override
    @Transactional
    public int restoreAllById(Iterable<UUID> ids) {
        Set<UUID> idSet = toIdSet(ids);

        return idSet.isEmpty() ? 0 : changeDeletedAt(idSet, null, BaseSpecification.hasDeletedAt());
    }

    // ---------- Thêm / cập nhật ----------

    @Override
    @Transactional
    public T add(T entity) {
        Assert.notNull(entity, "The entity must not be null!");

        em.persist(entity);
        em.flush();

        return entity;
    }

    @Override
    @Transactional
    public List<T> addAll(Iterable<T> entities) {
        List<T> list = toList(entities);
        Set<UUID> seen = new HashSet<>();

        for (int i = 0; i < list.size(); i++) {
            T entity = list.get(i);
            Assert.notNull(entity, "The entity must not be null!");

            //noinspection ConstantValue
            if (entity.getId() != null && !seen.add(entity.getId())) {
                throw duplicate(entity.getId());
            }

            em.persist(entity);

            if ((i + 1) % LOAD_BATCH_SIZE == 0) {
                em.flush();
                em.clear();
            }
        }

        em.flush();
        return list;
    }

    @Override
    @Transactional
    public T update(T entity) {
        Assert.notNull(entity, "The entity must not be null!");
        UUID id = requireId(entity);

        // Entity đang managed: dirty checking + Hibernate tự kiểm tra version khi flush
        if (em.contains(entity)) {
            return entity;
        }

        // em.find đọc từ cache cấp 1 nếu đã có, và merge phía sau dùng lại bản này
        T current = em.find(entityInformation.getJavaType(), id);
        //noinspection ConstantValue
        if (current == null) {
            throw notFound("entity", id);
        }
        if (current.getDeletedAt() != null) {
            throw alreadyDeleted(id);
        }
        if (versionAttribute != null && !Objects.equals(versionOf(current), versionOf(entity))) {
            throw staleVersion(id);
        }

        T merged = em.merge(entity);
        em.flush();
        return merged;
    }

    @Override
    @Transactional
    public List<T> updateAll(Iterable<T> entities) {
        List<T> list = toList(entities);
        if (list.isEmpty()) {
            return List.of();
        }

        Set<UUID> ids = new HashSet<>();
        for (T entity : list) {
            Assert.notNull(entity, "The entity must not be null!");
            if (!ids.add(requireId(entity))) {
                throw duplicate(entity.getId());
            }
        }

        int chunkSize = chunkSize();
        List<T> result = new ArrayList<>(list.size());

        for (int from = 0; from < list.size(); from += chunkSize) {
            List<T> chunk = list.subList(from, Math.min(from + chunkSize, list.size()));

            if (touchActive(chunk) < chunk.size()) {
                throwOnMismatch(chunk); // luôn ném
            }

            for (T entity : chunk) {
                result.add(em.contains(entity) ? entity : em.merge(entity));
            }

            em.flush();
            em.clear();
        }

        return result;
    }

    /**
     * UPDATE không đổi giá trị: đếm và khóa các bản ghi còn active (và đúng version nếu có).
     * Không bump version, không clear persistence context.
     */
    private int touchActive(List<T> chunk) {
        em.flush(); // đồng bộ version của entity managed trước khi so sánh

        Class<T> type = entityInformation.getJavaType();
        CriteriaBuilder cb = em.getCriteriaBuilder();

        CriteriaUpdate<T> update = cb.createCriteriaUpdate(type);
        Root<T> root = update.from(type);

        Path<Instant> deletedAt = root.get(BaseEntity_.DELETED_AT);
        update.set(deletedAt, deletedAt);

        update.where(matchEntities(chunk).and(BaseSpecification.active()).toPredicate(root, cb.createQuery(), cb));

        return em.createQuery(update).executeUpdate();
    }

    // ---------- Bulk update ----------

    /**
     * Cập nhật deletedAt bằng một câu UPDATE.
     *
     * <p>newValue = null nghĩa là khôi phục bản ghi.
     */
    private int changeDeletedAt(Collection<UUID> ids, @Nullable Instant newValue, Specification<T> requiredState) {
        Specification<T> specification = BaseSpecification.<T>byIds(ids).and(requiredState);

        return changeDeletedAt(specification, newValue);
    }

    /** Cập nhật theo Specification mà không cần danh sách ID. */
    private int changeDeletedAt(Specification<T> specification, @Nullable Instant newValue) {
        em.flush();

        Class<T> type = entityInformation.getJavaType();
        CriteriaBuilder cb = em.getCriteriaBuilder();

        CriteriaUpdate<T> update = cb.createCriteriaUpdate(type);
        Root<T> root = update.from(type);

        Expression<Instant> value = newValue == null ? cb.nullLiteral(Instant.class) : cb.literal(newValue);

        AppUserPrincipal userPrincipal = CurrentUser.getCurrentUser();

        update.set(root.<Instant>get(BaseEntity_.DELETED_AT), value);
        update.set(root.<Instant>get(BaseEntity_.UPDATED_AT), cb.literal(Instant.now()));
        if (userPrincipal != null) {
            update.set(root.get(BaseEntity_.UPDATED_BY), userPrincipal.userId().toString());
        }

        if (versionAttribute != null) {
            Path<Number> version = root.get(versionAttribute);
            update.set(version, cb.sum(version, 1));
        }

        CriteriaQuery<Object> query = cb.createQuery();
        Predicate predicate = specification.toPredicate(root, query, cb);
        update.where(predicate);

        int affectedRows = em.createQuery(update).executeUpdate();

        // Bulk update không đồng bộ trạng thái các entity đang được quản lý.
        // Clear để tránh đọc lại dữ liệu cũ từ persistence context.
        em.clear();

        return affectedRows;
    }

    /**
     * Xóa mềm theo entity. Điều kiện WHERE là (id) hoặc (id AND version) nếu entity có version.
     * Nếu số dòng bị ảnh hưởng ít hơn số entity thì chẩn đoán nguyên nhân rồi ném đúng loại lỗi.
     */
    private int softDeleteEntities(Iterable<? extends T> entities, Instant at) {
        List<T> all = new ArrayList<>(indexById(entities).values());
        int chunkSize = chunkSize();
        int total = 0;

        for (int from = 0; from < all.size(); from += chunkSize) {
            List<T> chunk = all.subList(from, Math.min(from + chunkSize, all.size()));

            int affected = changeDeletedAt(matchEntities(chunk).and(BaseSpecification.active()), at);
            if (affected < chunk.size()) {
                throwOnMismatch(chunk);
            }
            total += affected;
        }

        return total;
    }

    // ---------- Chẩn đoán lỗi (chỉ chạy ở đường lỗi) ----------

    /** Trạng thái hiện tại của một dòng trong DB. */
    private record RowState(
            @Nullable Instant deletedAt, @Nullable Object version) {}

    /**
     * Xác định vì sao UPDATE không khớp đủ dòng, theo thứ tự cho từng entity:
     * không tồn tại, đã xóa, rồi mới đến lệch version.
     * Lệch version là điều kiện duy nhất dẫn tới optimistic lock.
     */
    private void throwOnMismatch(Collection<T> entities) {
        Map<UUID, RowState> states =
                loadRowStates(entities.stream().map(this::requireId).toList());

        for (T entity : entities) {
            UUID id = requireId(entity);
            RowState state = states.get(id);

            if (state == null) {
                throw notFound("entity", id);
            }
            if (state.deletedAt() != null) {
                throw alreadyDeleted(id);
            }
            if (versionAttribute != null && !Objects.equals(state.version(), versionOf(entity))) {
                throw staleVersion(id);
            }
        }

        // Mọi dòng đều khớp khi kiểm tra lại: trạng thái đã đổi giữa UPDATE và truy vấn chẩn đoán
        throw new OptimisticLockingFailureException("Concurrent modification detected on "
                + entityInformation.getJavaType().getSimpleName());
    }

    /** Dùng cho thao tác theo id (không có version). */
    private void throwNotActive(UUID id) {
        RowState state = loadRowStates(List.of(id)).get(id);

        if (state == null) {
            throw notFound("entity", id);
        }
        if (state.deletedAt() != null) {
            throw alreadyDeleted(id);
        }

        throw new OptimisticLockingFailureException("Concurrent modification detected on "
                + entityInformation.getJavaType().getSimpleName());
    }

    private Map<UUID, RowState> loadRowStates(Collection<UUID> ids) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Tuple> cq = cb.createTupleQuery();
        Root<T> root = cq.from(entityInformation.getJavaType());

        List<Selection<?>> selections = new ArrayList<>();
        selections.add(root.get(BaseEntity_.ID));
        selections.add(root.get(BaseEntity_.DELETED_AT));
        if (versionAttribute != null) {
            selections.add(root.get(versionAttribute));
        }

        cq.select(cb.tuple(selections.toArray(Selection[]::new)));
        cq.where(BaseSpecification.<T>byIds(ids).toPredicate(root, cq, cb));

        Map<UUID, RowState> result = new HashMap<>();
        for (Tuple tuple : em.createQuery(cq).getResultList()) {
            result.put(
                    tuple.get(0, UUID.class),
                    new RowState(tuple.get(1, Instant.class), versionAttribute != null ? tuple.get(2) : null));
        }
        return result;
    }

    // ---------- Optimistic lock helpers ----------

    private int chunkSize() {
        return versionAttribute == null ? LOAD_BATCH_SIZE : VERSIONED_CHUNK_SIZE;
    }

    /** Không version: id IN (...). Có version: (id = ? AND version = ?) OR (...). */
    private Specification<T> matchEntities(List<T> chunk) {
        return versionAttribute == null
                ? BaseSpecification.<T>byIds(chunk.stream().map(this::requireId).toList())
                : byIdAndVersion(chunk);
    }

    /** Version được đọc lúc build predicate, sau khi đã flush. */
    private Specification<T> byIdAndVersion(Collection<T> entities) {
        String versionAttr = Objects.requireNonNull(versionAttribute);

        return (root, query, cb) -> {
            List<Predicate> pairs = new ArrayList<>(entities.size());
            for (T entity : entities) {
                pairs.add(cb.and(
                        cb.equal(root.get(BaseEntity_.ID), requireId(entity)),
                        cb.equal(root.get(versionAttr), versionOf(entity))));
            }
            return cb.or(pairs.toArray(Predicate[]::new));
        };
    }

    private Map<UUID, T> indexById(Iterable<? extends T> entities) {
        Map<UUID, T> map = new LinkedHashMap<>();

        for (T entity : entities) {
            Assert.notNull(entity, "The entity must not be null!");
            map.putIfAbsent(requireId(entity), entity);
        }

        return map;
    }

    private Object versionOf(T entity) {
        return em.getEntityManagerFactory().getPersistenceUnitUtil().getVersion(entity);
    }

    // ---------- Helpers ----------

    private @Nullable String resolveVersionAttribute(Class<T> type) {
        return em.getMetamodel().entity(type).getSingularAttributes().stream()
                .filter(SingularAttribute::isVersion)
                .map(Attribute::getName)
                .findFirst()
                .orElse(null);
    }

    private @NonNull UUID requireId(T entity) {
        return Objects.requireNonNull(entity.getId(), "entity id");
    }

    private Set<UUID> toIdSet(Iterable<UUID> ids) {
        Set<UUID> result = new LinkedHashSet<>();

        ids.forEach(id -> {
            Assert.notNull(id, "The given id must not be null!");
            result.add(id);
        });

        return result;
    }

    private EmptyResultDataAccessException notFound(String what, Object id) {
        return new EmptyResultDataAccessException(
                "No %s %s with id %s exists!".formatted(what, entityInformation.getJavaType(), id), 1);
    }

    private EntityAlreadyDeletedException alreadyDeleted(UUID id) {
        return new EntityAlreadyDeletedException(entityInformation.getJavaType(), id);
    }

    private ObjectOptimisticLockingFailureException staleVersion(UUID id) {
        return new ObjectOptimisticLockingFailureException(entityInformation.getJavaType(), id);
    }

    private DuplicateIdException duplicate(UUID id) {
        return new DuplicateIdException(entityInformation.getJavaType(), id);
    }

    private static <E> List<E> toList(Iterable<E> items) {
        List<E> list = new ArrayList<>();
        items.forEach(list::add);
        return list;
    }
}
