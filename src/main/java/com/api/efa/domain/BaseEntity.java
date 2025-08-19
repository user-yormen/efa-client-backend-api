package com.api.efa.domain;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.io.Serializable;
import java.time.Instant;

/**
 * Base entity class with common fields and behavior for all entities.
 *
 * @param <ID> the type of the entity's identifier
 */
@MappedSuperclass
//@Getter
//@Setter
@Data
public abstract class BaseEntity<ID extends Serializable> implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private ID id;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name = "deleted")
    private boolean deleted = false;

    /**
     * Checks if the entity is new (has not been persisted yet).
     *
     * @return true if the entity is new, false otherwise
     */
    @Transient
    public boolean isNew() {
        return id == null;
    }

    /**
     * Marks the entity as deleted (soft delete).
     */
    public void markAsDeleted() {
        this.deleted = true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        BaseEntity<?> that = (BaseEntity<?>) o;

        if (id == null || that.id == null) return false;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id=" + id +
                ", created=" + (createdAt != null ? createdAt : "") +
                ", updated=" + (updatedAt != null ? updatedAt : "") +
                ")";
    }
}
