package com.api.efa.repository;

import com.api.efa.domain.ApplicationInvestment;
import com.api.efa.domain.Company;
import com.api.efa.domain.InvestmentRequest;
import com.api.efa.repository.common.BaseRepository;
import com.api.efa.util.InvestmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for InvestmentRequest entity.
 */
@Repository
public interface InvestmentRequestRepository extends BaseRepository<InvestmentRequest, UUID> {

    /**
     * Find all investment requests for a specific company.
     *
     * @param company  the company
     * @param pageable pagination information
     * @return a page of investment requests for the given company
     */
    Page<InvestmentRequest> findByCompany(Company company, Pageable pageable);

    /**
     * Find investment requests by status for a specific company.
     *
     * @param company  the company
     * @param status   the status to filter by
     * @param pageable pagination information
     * @return a page of investment requests matching the criteria
     */
    Page<InvestmentRequest> findByCompanyAndStatus(
            Company company,
            InvestmentStatus status,
            Pageable pageable);

//    /**
//     * Find investment requests by user ID.
//     *
//     * @param userId   the ID of the user
//     * @param pageable pagination information
//     * @return a page of investment requests for the given user
//     */
//    @Query("SELECT r FROM InvestmentRequest r WHERE r.user.userId = :userId")
//    Page<InvestmentRequest> findByUserId(@Param("userId") UUID userId, Pageable pageable);

    /**
     * Find investment requests by instrument.
     *
     * @param instrument the investment instrument
     * @param pageable   pagination information
     * @return a page of investment requests for the given instrument
     */
    Page<InvestmentRequest> findByInstrument(ApplicationInvestment instrument, Pageable pageable);

    /**
     * Count investment requests by status for a specific company.
     *
     * @param company the company
     * @param status  the status to count
     * @return the count of investment requests with the given status
     */
    long countByCompanyAndStatus(Company company, InvestmentStatus status);

    /**
     * Find investment requests submitted within a date range.
     *
     * @param startDate the start date (inclusive)
     * @param endDate   the end date (exclusive)
     * @param pageable  pagination information
     * @return a page of investment requests submitted within the date range
     */
    Page<InvestmentRequest> findBySubmittedAtBetween(Instant startDate, Instant endDate, Pageable pageable);

//    /**
//     * Find investment requests by company and user ID.
//     *
//     * @param company the company
//     * @param userId  the ID of the user
//     * @return a list of investment requests matching the criteria
//     */
//    @Query("SELECT r FROM InvestmentRequest r WHERE r.company = :company AND r.user.userId = :userId")
//    List<InvestmentRequest> findByCompanyAndUserId(
//            @Param("company") Company company,
//            @Param("userId") UUID userId);

//    /**
//     * Check if an active investment request exists for the given user and instrument.
//     *
//     * @param userId      the ID of the user
//     * @param instrument  the investment instrument
//     * @return true if an active investment request exists, false otherwise
//     */
//    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END " +
//           "FROM InvestmentRequest r " +
//           "WHERE r.user.userId = :userId AND r.instrument = :instrument " +
//           "AND r.status IN (com.api.efa.util.InvestmentStatus.PENDING, " +
//           "com.api.efa.util.InvestmentStatus.APPROVED)")
//    boolean existsActiveRequestByUserAndInstrument(
//            @Param("userId") UUID userId,
//            @Param("instrument") ApplicationInvestment instrument);


    /**
     * Find an investment request by ID and company.
     *
     * @param id       the ID of the request
     * @param companyId  the company ID
     * @return the found investment request
     */
    Optional<InvestmentRequest> findByIdAndCompanyId(UUID id, UUID companyId);

    Page<InvestmentRequest> findByCompanyIdAndStatus(UUID id, InvestmentStatus status, Pageable pageable);

    Page<InvestmentRequest> findByCompanyId(UUID id, Pageable pageable);
}
