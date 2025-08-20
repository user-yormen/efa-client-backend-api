package com.api.efa.repository;

import com.api.efa.domain.ApplicationInvestment;
import com.api.efa.domain.Company;
import com.api.efa.repository.common.BaseRepository;
import com.api.efa.util.InstrumentType;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Repository interface for ApplicationInvestment entity.
 */
@Repository
public interface ApplicationInvestmentRepository extends BaseRepository<ApplicationInvestment, UUID> {

    /**
     * Find all instruments for a specific company.
     *
     * @param company  the company
     * @param pageable pagination information
     * @return a page of instruments for the given company
     */
    Page<ApplicationInvestment> findAlByCompany(Company company, Pageable pageable);

    /**
     * Find active instruments for a specific company.
     *
     * @param company  the company
     * @param active   whether the instrument is active
     * @param pageable pagination information
     * @return a page of active/inactive instruments for the given company
     */
    Page<ApplicationInvestment> findByCompanyAndActive(Company company, boolean active, Pageable pageable);

    /**
     * Find instruments by type and risk level.
     *
     * @param type      the instrument type
     * @param riskLevel the risk level (1-5)
     * @param pageable  pagination information
     * @return a page of instruments matching the criteria
     */
    Page<ApplicationInvestment> findByTypesAndRiskLevel(
            Set<InstrumentType> type,
            int riskLevel,
            Pageable pageable);

    /**
     * Find instruments with minimum expected return rate.
     *
     * @param minReturn the minimum expected return rate
     * @param pageable pagination information
     * @return a page of instruments with at least the specified return rate
     */
    Page<ApplicationInvestment> findByExpectedReturnRateGreaterThanEqual(
            BigDecimal minReturn,
            Pageable pageable);

    /**
     * Find instruments by company and type.
     *
     * @param company the company
     * @param type    the instrument type
     * @return a list of instruments matching the criteria
     */
    List<ApplicationInvestment> findByCompanyAndTypes(Company company, Set<InstrumentType> type);

    /**
     * Search instruments by name or description with pagination.
     *
     * @param query    the search query
     * @param pageable pagination information
     * @return a page of instruments matching the search criteria
     */
    @Query("SELECT i FROM ApplicationInvestment i WHERE " +
            "(:query IS NULL OR :query = '' OR " +
            "LOWER(i.appName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(i.details.description) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<ApplicationInvestment> search(@Param("query") String query, Pageable pageable);

//    @Query("SELECT i FROM ApplicationInvestment i WHERE " +
//            "LOWER(i.appName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
//            "LOWER(i.details.description) LIKE LOWER(CONCAT('%', :query, '%'))")
//    Page<ApplicationInvestment> search(@Param("query") String query, Pageable pageable);

    /**
     * Count active instruments for a company.
     *
     * @param company the company
     * @return the count of active instruments
     */
    long countByCompanyAndActive(Company company, boolean active);

    Optional<ApplicationInvestment> findByIdAndCompany(UUID id, @NotNull Company company);
}
