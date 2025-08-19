package com.api.efa.service;

import com.api.efa.domain.Company;
import com.api.efa.repository.CompanyRepository;
import com.api.efa.service.impl.CompanyService;
import com.api.efa.dto.company.CompanyRequest;
import com.api.efa.exception.DuplicateResourceException;
import com.api.efa.exception.NotFoundException;
import com.api.efa.mapper.CompanyMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.keycloak.representations.idm.UserRepresentation;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompanyServiceTest {

    @Mock
    private CompanyRepository companyRepository;

    @Mock
    private CompanyMapper companyMapper;

    @InjectMocks
    private CompanyService companyService;

    private Company company;
    private CompanyRequest companyRequest;
    private final UUID companyId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        // Setup test data
        company = new Company();
        company.setId(companyId);
        company.setLegalName("Test Company");
        company.setRegistrationNumber("123456789");
//        company.setContactEmail("test@example.com");

        companyRequest = new CompanyRequest();
        companyRequest.setLegalName("Test Company");
        companyRequest.setRegistrationNumber("123456789");
        companyRequest.setContactEmail("test@example.com");
    }

    @Test
    void createCompany_ShouldCreateCompany_WhenDataIsValid() {
        // Given
        when(companyRepository.existsByRegistrationNumber(anyString())).thenReturn(false);
//        when(companyRepository.existsByContactEmail(anyString())).thenReturn(false);
        when(companyMapper.toEntity(any(CompanyRequest.class))).thenReturn(company);
        when(companyRepository.save(any(Company.class))).thenReturn(company);
        UserRepresentation user = new UserRepresentation();

        // When
        Company result = companyService.createCompany(user, companyRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(companyId);
        verify(companyRepository, times(1)).save(any(Company.class));
    }

    @Test
    void createCompany_ShouldThrowException_WhenRegistrationNumberExists() {
        // Given
        UserRepresentation user = new UserRepresentation();

        when(companyRepository.existsByRegistrationNumber(anyString())).thenReturn(true);

        // When/Then
        assertThatThrownBy(() -> companyService.createCompany(user, companyRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("already exists");
        
        verify(companyRepository, never()).save(any(Company.class));
    }

    @Test
    void createCompany_ShouldThrowException_WhenContactEmailExists() {
        // Given
        UserRepresentation user = new UserRepresentation();

        when(companyRepository.existsByRegistrationNumber(anyString())).thenReturn(false);
//        when(companyRepository.existsByContactEmail(anyString())).thenReturn(true);

        // When/Then
        assertThatThrownBy(() -> companyService.createCompany(user, companyRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("already exists");
        
        verify(companyRepository, never()).save(any(Company.class));
    }

    @Test
    void findById_ShouldReturnCompany_WhenCompanyExists() {
        // Given
        when(companyRepository.findById(companyId)).thenReturn(Optional.of(company));

        // When
        Company result = companyService.findById(companyId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(companyId);
    }

    @Test
    void findById_ShouldThrowException_WhenCompanyNotFound() {
        // Given
        when(companyRepository.findById(any(UUID.class))).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> companyService.findById(companyId))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("not found");
    }

    @Test
    void updateCompany_ShouldUpdateCompany_WhenDataIsValid() {
        // Given
        Company updatedCompany = new Company();
        updatedCompany.setId(companyId);
        updatedCompany.setLegalName("Updated Company");
        updatedCompany.setRegistrationNumber("987654321");
//        updatedCompany.setContactEmail("updated@example.com");

        when(companyRepository.findById(companyId)).thenReturn(Optional.of(company));
        when(companyRepository.existsByRegistrationNumberAndIdNot(anyString(), any(UUID.class))).thenReturn(false);
//        when(companyRepository.existsByContactEmailAndIdNot(anyString(), any(UUID.class))).thenReturn(false);
        when(companyRepository.save(any(Company.class))).thenReturn(updatedCompany);

        // When
        Company result = companyService.updateCompany(companyId, companyRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getLegalName()).isEqualTo("Updated Company");
        verify(companyRepository, times(1)).save(any(Company.class));
    }

    @Test
    void deleteCompany_ShouldDeleteCompany_WhenCompanyExists() {
        // Given
        when(companyRepository.existsById(companyId)).thenReturn(true);

        // When
        companyService.deleteCompany(companyId);

        // Then
        verify(companyRepository, times(1)).deleteById(companyId);
    }

    @Test
    void deleteCompany_ShouldThrowException_WhenCompanyNotFound() {
        // Given
        when(companyRepository.existsById(companyId)).thenReturn(false);

        // When/Then
        assertThatThrownBy(() -> companyService.deleteCompany(companyId))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("not found");
        
        verify(companyRepository, never()).deleteById(any(UUID.class));
    }
}
