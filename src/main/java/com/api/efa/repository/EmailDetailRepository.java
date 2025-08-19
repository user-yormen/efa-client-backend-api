package com.api.efa.repository;

import com.api.efa.domain.EmailDetail;
import com.api.efa.repository.common.BaseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmailDetailRepository extends BaseRepository<EmailDetail, String> {

    @Override
    @Query("""
        SELECT up FROM EmailDetail up
        WHERE (:query IS NULL OR
               up.email LIKE %:query%)
    """)
    Page<EmailDetail> search(@Param("query") String query, Pageable pageable);


    Optional<EmailDetail> findById(String id);
    Optional<EmailDetail> findByVerificationCodeAndVerificationReferenceAndId(String verificationCode, String verificationReference, String id);
}
