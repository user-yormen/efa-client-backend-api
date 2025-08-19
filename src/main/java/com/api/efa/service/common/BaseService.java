package com.api.efa.service.common;

import com.api.efa.domain.BaseEntity;
import com.api.efa.repository.common.BaseRepository;
import com.api.efa.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.util.List;
import java.util.Optional;

/**
 * Base service class providing common CRUD operations.
 *
 * @param <T>  the entity type
 * @param <ID> the ID type of the entity
 * @param <DTO>  the data transfer object in the service
 */
@RequiredArgsConstructor
public abstract class BaseService<T, ID, DTO> {
    protected abstract BaseRepository<T, ID> getRepository();

    // 1. Save (Create/Update)
    @Transactional
    public DTO save(DTO dto) {
        T entity = convertToEntity(dto);
        T savedEntity = getRepository().save(entity);
        return convertToDto(savedEntity);
    }
    @Transactional
    public T saveEntity(T entity) {
        return getRepository().save(entity);
    }

    // Update by ID
    @Transactional
    public DTO update(ID id, DTO dto) {
        return getRepository().findById(id)
                .map(existingEntity -> {
                    T updatedEntity = convertToEntity(dto);
                    updatedEntity = getRepository().save(updatedEntity);
                    return convertToDto(updatedEntity);
                })
                .orElseThrow(() -> new NotFoundException("Resource with ID " + id + " not found"));
    }

    // 2.0 Find by ID
    public T findByIdToEntity(ID id) {
        return getRepository().findById(id)
                .orElseThrow(() -> new NotFoundException("Resource not found"));
    }

    // 2.1 Find by ID
    public DTO findByIdToDTO(ID id) {
        var entity = getRepository().findById(id);
        return entity
                .map(this::convertToDto)
                .orElseThrow(() -> new NotFoundException("Resource not found"));
    }

    // 3. List with Pagination
    public Page<DTO> list(Pageable pageable) {
        return getRepository().findAll(pageable)
                .map(this::convertToDto);
    }

    // 4. Search with Pagination
//    public abstract Page<DTO> search(String query, Pageable pageable);
    public Page<DTO> search(String query, Pageable pageable) {
        return getRepository().search(query, pageable)
                .map(this::convertToDto);
    }

    // 4. Delete object
    // Delete by entity
    public void delete(DTO dto) {
        T entity = convertToEntity(dto);
        getRepository().delete(entity);
    }

    // Delete by ID
    public void deleteById(ID id) {
        if (!getRepository().existsById(id)) {
            throw new NotFoundException("Resource with ID " + id + " not found");
        }
        getRepository().deleteById(id);
    }

    // Count all records
    public long count() {
        return getRepository().count();
    }


    // Conversion methods (to be implemented by concrete services)
    public abstract T convertToEntity(DTO dto);

    public abstract DTO convertToDto(T entity);

    public Authentication getAuthenticationPrincipal(){
        return SecurityContextHolder.getContext().getAuthentication();
    }
}
