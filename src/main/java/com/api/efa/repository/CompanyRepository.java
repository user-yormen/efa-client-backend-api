package com.api.efa.repository;

import com.api.efa.domain.ApplicationInvestment;
import com.api.efa.domain.Company;
import com.api.efa.domain.CompanyUser;
import com.api.efa.repository.common.BaseRepository;
import com.api.efa.util.Industry;
import com.api.efa.util.VerificationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Repository interface for Company entity.
 */
@Repository
public interface CompanyRepository extends BaseRepository<Company, UUID> {
    
    /**
     * Find a company by its registration number.
     *
     * @param registrationNumber the registration number
     * @return an Optional containing the company if found, empty otherwise
     */
    Optional<Company> findByRegistrationNumber(String registrationNumber);

    Optional<Company> findByCompanyUsers(Set<CompanyUser> companyUsers);

    /**
     * Find companies by verification status.
     *
     * @param status   the verification status
     * @param pageable pagination information
     * @return a page of companies with the given verification status
     */
    Page<Company> findByVerificationStatus(VerificationStatus status, Pageable pageable);

//    Page<Company> findAllById(UUID id, Pageable pageable);

    /**
     * Check if a company with the given registration number exists.
     *
     * @param registrationNumber the registration number to check
     * @return true if a company with the given registration number exists, false otherwise
     */
    boolean existsByRegistrationNumber(String registrationNumber);
    
//    /**
//     * Check if a company with the given contact email exists.
//     *
//     * @param email the email to check
//     * @return true if a company with the given email exists, false otherwise
//     */
//    boolean existsByContactEmail(String email);
    
    /**
     * Find companies by industry with pagination.
     *
     * @param industry the industry to filter by
     * @param pageable pagination information
     * @return a page of companies in the given industry
     */
    Page<Company> findByIndustry(Industry industry, Pageable pageable);
    
    /**
     * Search companies by name or registration number with pagination.
     *
     * @param query    the search query
     * @param pageable pagination information
     * @return a page of companies matching the search criteria
     */
    @Override
    @Query("SELECT c FROM Company c WHERE " +
           "LOWER(c.legalName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(c.registrationNumber) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<Company> search(@Param("query") String query, Pageable pageable);


    /**
     * Check if a company with the given registration number exists, excluding the given ID.
     *
     * @param registrationNumber the registration number to check
     * @param id the ID to exclude
     * @return true if a company with the given registration number and different ID exists, false otherwise
     */
    boolean existsByRegistrationNumberAndIdNot(String registrationNumber, UUID id);

//    /**
//     * Check if a company with the given contact email exists, excluding the given ID.
//     *
//     * @param email the email to check
//     * @param id the ID to exclude
//     * @return true if a company with the given email and different ID exists, false otherwise
//     */
//    boolean existsByContactEmailAndIdNot(String email, UUID id);

    /**
     * Delete a company.
     *
     * @param id the ID of the company to delete
     */
//    void delete(UUID id);

}
