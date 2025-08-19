package com.api.efa.controller;

import com.api.efa.domain.Company;
import com.api.efa.service.impl.CompanyService;
import com.api.efa.dto.company.CompanyRequest;
import com.api.efa.dto.company.CompanyResponse;
import com.api.efa.mapper.CompanyMapper;
import com.api.efa.util.VerificationStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CompanyController.class)
@AutoConfigureMockMvc(addFilters = false) // Disable security filters for testing
class CompanyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

//    @MockBean
    private CompanyService companyService;

//    @MockBean
    private CompanyMapper companyMapper;

    private final UUID companyId = UUID.randomUUID();
    private final String baseUrl = "/api/v1/companies";

    @Test
    @WithMockUser(roles = "ADMIN")
    void createCompany_ShouldReturnCreated_WhenDataIsValid() throws Exception {
        // Given
        CompanyRequest request = createCompanyRequest();
        UserRepresentation user = new UserRepresentation();

        Company company = createCompany();
        CompanyResponse response = createCompanyResponse(company);

        when(companyMapper.toEntity(any(CompanyRequest.class))).thenReturn(company);
        when(companyService.createCompany(user, any(CompanyRequest.class))).thenReturn(company);
        when(companyMapper.toResponse(any(Company.class))).thenReturn(response);

        // When/Then
        mockMvc.perform(post(baseUrl)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.id", is(companyId.toString())));
    }

    @Test
    @WithMockUser(roles = "USER")
    void getCompany_ShouldReturnCompany_WhenCompanyExists() throws Exception {
        // Given
        Company company = createCompany();
        CompanyResponse response = createCompanyResponse(company);

        when(companyService.findById(companyId)).thenReturn(company);
        when(companyMapper.toResponse(any(Company.class))).thenReturn(response);

        // When/Then
        mockMvc.perform(get(baseUrl + "/" + companyId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.id", is(companyId.toString())));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateCompany_ShouldReturnUpdatedCompany_WhenDataIsValid() throws Exception {
        // Given
        CompanyRequest request = createCompanyRequest();
        Company company = createCompany();
        CompanyResponse response = createCompanyResponse(company);

        when(companyService.updateCompany(eq(companyId), any(CompanyRequest.class))).thenReturn(company);
        when(companyMapper.toResponse(any(Company.class))).thenReturn(response);

        // When/Then
        mockMvc.perform(put(baseUrl + "/" + companyId)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message", containsString("updated")))
                .andExpect(jsonPath("$.data.id", is(companyId.toString())));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteCompany_ShouldReturnNoContent_WhenCompanyExists() throws Exception {
        // Given
        doNothing().when(companyService).deleteCompany(companyId);

        // When/Then
        mockMvc.perform(delete(baseUrl + "/" + companyId)
                .with(csrf()))
                .andExpect(status().isNoContent());

        verify(companyService, times(1)).deleteCompany(companyId);
    }

    @Test
    @WithMockUser(roles = "USER")
    void getAllCompanies_ShouldReturnPageOfCompanies() throws Exception {
        // Given
        Company company = createCompany();
        CompanyResponse response = createCompanyResponse(company);
        Page<Company> page = new PageImpl<>(Collections.singletonList(company));
        Pageable pageable = PageRequest.of(0, 10);

        when(companyService.findAll(any(Pageable.class))).thenReturn(page);
        when(companyMapper.toResponse(any(Company.class))).thenReturn(response);

        // When/Then
        mockMvc.perform(get(baseUrl)
                .param("page", "0")
                .param("size", "10")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.content", hasSize(1)))
                .andExpect(jsonPath("$.data.content[0].id", is(companyId.toString())));
    }

    @Test
    @WithMockUser(roles = "USER")
    void searchCompanies_ShouldReturnMatchingCompanies() throws Exception {
        // Given
        String query = "test";
        Company company = createCompany();
        CompanyResponse response = createCompanyResponse(company);
        Page<Company> page = new PageImpl<>(Collections.singletonList(company));

        when(companyService.search(eq(query), any(Pageable.class))).thenReturn(page);
        when(companyMapper.toResponse(any(Company.class))).thenReturn(response);

        // When/Then
        mockMvc.perform(get(baseUrl + "/search")
                .param("query", query)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.content", hasSize(1)))
                .andExpect(jsonPath("$.data.content[0].id", is(companyId.toString())));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateVerificationStatus_ShouldReturnUpdatedCompany_WhenStatusIsValid() throws Exception {
        // Given
        String status = "VERIFIED";
        Company company = createCompany();
        CompanyResponse response = createCompanyResponse(company);

        when(companyService.updateVerificationStatus(eq(companyId), any(VerificationStatus.class))).thenReturn(company);
        when(companyMapper.toResponse(any(Company.class))).thenReturn(response);

        // When/Then
        mockMvc.perform(patch(baseUrl + "/" + companyId + "/verification-status")
                .with(csrf())
                .param("status", status)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message", containsString("updated")))
                .andExpect(jsonPath("$.data.id", is(companyId.toString())));
    }

    // Helper methods
    private Company createCompany() {
        Company company = new Company();
        company.setId(companyId);
        company.setLegalName("Test Company");
        company.setRegistrationNumber("123456789");
        company.setContactEmail("test@example.com");
        return company;
    }

    private CompanyRequest createCompanyRequest() {
        CompanyRequest request = new CompanyRequest();
        request.setLegalName("Test Company");
        request.setRegistrationNumber("123456789");
        request.setContactEmail("test@example.com");
        return request;
    }

    private CompanyResponse createCompanyResponse(Company company) {
        CompanyResponse response = new CompanyResponse();
        response.setId(company.getId());
        response.setLegalName(company.getLegalName());
        response.setRegistrationNumber(company.getRegistrationNumber());
        response.setContactEmail(company.getContactEmail());
        return response;
    }
}
