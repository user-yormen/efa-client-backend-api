package com.api.efa.repository.common;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.NoRepositoryBean;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Base repository interface with common operations for all entities.
 *
 * @param <T>  the entity type
 * @param <ID> the ID type of the entity
 */
@Repository
@NoRepositoryBean  // This prevents Spring from trying to create an instance
public interface BaseRepository<T, ID> extends JpaRepository<T, ID> {
    Optional<T> findById(ID id);

    Page<T> findAll(Pageable pageable);

//    Page<T> search(String query, Pageable pageable);

    @Query("SELECT e FROM #{#entityName} e WHERE 1=0")
    Page<T> search(String query, Pageable pageable);

    default List<T> findByIdIn(List<ID> ids) {
        throw new UnsupportedOperationException("Not supported for composite keys");
    }
    boolean existsById(ID id);

    long count();
}
