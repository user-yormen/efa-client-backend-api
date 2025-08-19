//package com.api.efa.repository;
//
//import com.api.efa.domain.BaseEntity;
//import com.api.efa.repository.common.BaseRepository;
//import jakarta.persistence.EntityManager;
//import jakarta.persistence.PersistenceContext;
//import org.springframework.data.jpa.repository.support.JpaEntityInformation;
//import org.springframework.data.jpa.repository.support.SimpleJpaRepository;
//
//import java.io.Serializable;
//import java.util.Optional;
//
///**
// * Base repository implementation providing common CRUD operations with soft delete support.
// *
// * @param <T>  the entity type
// * @param <ID> the ID type of the entity
// */
//public class BaseRepositoryImpl<T extends BaseEntity<ID>, ID extends Serializable>
//        extends SimpleJpaRepository<T, ID> implements BaseRepository<T, ID> {
//
//    @PersistenceContext
//    private final EntityManager entityManager;
//
//    /**
//     * Creates a new {@link BaseRepositoryImpl} for the given {@link JpaEntityInformation} and {@link EntityManager}.
//     *
//     * @param entityInformation the entity information
//     * @param entityManager    the entity manager
//     */
//    public BaseRepositoryImpl(JpaEntityInformation<T, ?> entityInformation, EntityManager entityManager) {
//        super(entityInformation, entityManager);
//        this.entityManager = entityManager;
//    }
//
////    @Override
//    public Optional<T> findByIdIncludingDeleted(ID id) {
//        return findById(id);
//    }
//
////    @Override
//    public void softDelete(ID id) {
//        T entity = findById(id).orElseThrow(() ->
//            new IllegalArgumentException("Entity not found with id: " + id));
//        entity.markAsDeleted();
//        save(entity);
//    }
//
////    @Override
//    public void restore(ID id) {
//        T entity = findById(id).orElseThrow(() ->
//            new IllegalArgumentException("Entity not found with id: " + id));
//        entity.setDeleted(false);
//        save(entity);
//    }
//
//    @Override
//    public void delete(T entity) {
//        // Override to perform soft delete instead of hard delete
//        entity.markAsDeleted();
//        save(entity);
//    }
//
//    @Override
//    public void deleteById(ID id) {
//        // Override to perform soft delete instead of hard delete
////        softDelete(id);
//        delete(getById(id));
//    }
//
//    @Override
//    public void deleteAll(Iterable<? extends T> entities) {
//        // Override to perform soft delete instead of hard delete
//        entities.forEach(this::delete);
//    }
//
//    @Override
//    public void deleteAll() {
//        // Override to prevent accidental mass deletion
//        throw new UnsupportedOperationException("Bulk deletion is not supported. Use deleteAll(Iterable) instead.");
//    }
//}
