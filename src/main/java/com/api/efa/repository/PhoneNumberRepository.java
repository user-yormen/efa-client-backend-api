package com.api.efa.repository;

import com.api.efa.domain.PhoneNumber;
import com.api.efa.repository.common.BaseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PhoneNumberRepository extends BaseRepository<PhoneNumber, UUID> {

    @Override
    @Query("""
        SELECT up FROM PhoneNumber up 
        WHERE (:query IS NULL OR 
               up.phoneNumber LIKE %:query%)
    """)
    Page<PhoneNumber> search(@Param("query") String query, Pageable pageable);

}
