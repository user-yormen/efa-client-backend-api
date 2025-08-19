//package com.api.efa.repository;
//
//import com.api.efa.domain.Company;
//import com.api.efa.domain.CompanyAdmin;
//import com.api.efa.repository.common.BaseRepository;
//import com.api.efa.util.CompanyRole;
//import org.springframework.data.domain.Page;
//import org.springframework.data.jpa.repository.Query;
//import org.springframework.data.repository.query.Param;
//import org.springframework.stereotype.Repository;
//
//import java.util.List;
//import java.util.Optional;
//import java.util.UUID;
//
///**
// * Repository interface for CompanyAdmin entity.
// */
//@Repository
//public interface CompanyAdminRepository extends BaseRepository<CompanyAdmin, UUID> {
//    /**
//     * Find a company admin by user ID.
//     *
//     * @param userId the ID of the user
//     * @return an Optional containing the company admin if found
//     */
//    Optional<CompanyAdmin> findByUserId(String userId);
//
//    /**
//     * Find all admins for a specific company.
//     *
//     * @param company the company
//     * @return a list of company admins for the given company
//     */
//    List<CompanyAdmin> findByCompany(Company company);
//
//    /**
//     * Find all admins with a specific role for a company.
//     *
//     * @param company the company
//     * @param role    the role to filter by
//     * @return a list of company admins matching the criteria
//     */
//    List<CompanyAdmin> findByCompanyAndRole(Company company, CompanyRole role);
//
//    /**
//     * Check if a user is an admin for any company.
//     *
//     * @param userId the ID of the user
//     * @return true if the user is an admin for any company
//     */
//    boolean existsByUserId(String userId);
//
//    /**
//     * Check if a user is an admin for a specific company.
//     *
//     * @param userId  the ID of the user
//     * @param company the company
//     * @return true if the user is an admin for the specified company
//     */
//    boolean existsByUserIdAndCompany(String userId, Company company);
//
//    /**
//     * Check if a user has a specific role for a company.
//     *
//     * @param userId  the ID of the user
//     * @param company the company
//     * @param role    the role to check
//     * @return true if the user has the specified role for the company
//     */
//    boolean existsByUserIdAndCompanyAndRole(String userId, Company company, CompanyRole role);
//
//    /**
//     * Count the number of admins for a company.
//     *
//     * @param company the company
//     * @return the count of admins for the company
//     */
//    long countByCompany(Company company);
//
//    /**
//     * Find all company admins with pagination.
//     *
//     * @param company  the company
//     * @param pageable pagination information
//     * @return a page of company admins
//     */
//    @Query("SELECT ca FROM CompanyAdmin ca WHERE ca.company = :company")
//    Page<CompanyAdmin> findByCompanyWithPagination(
//            @Param("company") Company company,
//            org.springframework.data.domain.Pageable pageable);
//}
