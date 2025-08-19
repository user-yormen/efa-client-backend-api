package com.api.efa.mapper;

import com.api.efa.controller.BaseMapper;
import com.api.efa.domain.Company;
import com.api.efa.dto.company.CompanyRequest;
import com.api.efa.dto.company.CompanyResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;
import org.springframework.stereotype.Component;

/**
 * Mapper for converting between Company entities and DTOs.
 */
@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
@Component
public class CompanyMapper implements BaseMapper<Company, CompanyRequest> {

//    CompanyMapper INSTANCE = Mappers.getMapper(CompanyMapper.class);

    /**
     * Convert a CompanyRequest to a Company entity.
     *
     * @param request the CompanyRequest to convert
     * @return the converted Company entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "verificationStatus", ignore = true)
    @Override
    public Company toEntity(CompanyRequest request){
        return Company.builder()
                .legalName(request.getLegalName())
                .registrationNumber(request.getRegistrationNumber())
                .industry(request.getIndustry())
                .webhookUrl(request.getWebhookUrl())
                .build();
    }

    @Override
    public CompanyRequest toDto(Company entity) {
        return null;
    }

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "verificationStatus", ignore = true)
    @Override
    public void updateEntityFromDto(CompanyRequest companyRequest, Company entity) {

    }

    /**
     * Convert a Company entity to a CompanyResponse.
     *
     * @param company the Company entity to convert
     * @return the converted CompanyResponse
     */
    public CompanyResponse toResponse(Company company){
        return null;
    }

    /**
     * Update a Company entity from a CompanyRequest.
     *
     * @param request the CompanyRequest with updated values
     * @param company the Company entity to update
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "verificationStatus", ignore = true)
    void updateFromRequest(CompanyRequest request, @MappingTarget Company company){

    }

    /**
     * Convert a Company entity to a CompanyRequest.
     * This is useful for pre-populating update forms.
     *
     * @param company the Company entity to convert
     * @return the converted CompanyRequest
     */
    public CompanyRequest toRequest(Company company){
        return null;
    }
}
