package com.api.efa.repository;

import com.api.efa.domain.CompanyUser;
import com.api.efa.repository.common.BaseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CompanyUserRepository extends BaseRepository<CompanyUser, String> {

//    boolean existsByUserId(UUID userId);
//    boolean existsByUserIdAndCompanyId(UUID userId, UUID companyId);

    Page<CompanyUser> findAllByCompanyId(String id, Pageable pageable);

    Optional<CompanyUser> findByKeycloakUserId(String keycloakUserId);
}
