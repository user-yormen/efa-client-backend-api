package com.api.efa.mapper;

import com.api.efa.controller.BaseMapper;
import com.api.efa.domain.Company;
import com.api.efa.domain.CompanyUser;
import com.api.efa.dto.companyuser.CompanyUserRequest;
import com.api.efa.dto.companyuser.CompanyUserResponse;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.springframework.stereotype.Component;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
@Component
public class CompanyUserMapper implements BaseMapper<CompanyUser, CompanyUserResponse> {

    @Override
    public CompanyUserResponse toDto(CompanyUser entity) {
        return CompanyUserResponse.builder()
                .company(entity.getCompany().getId())
                .id(entity.getId())
                .firstName(entity.getFirstName())
                .lastName(entity.getLastName())
//                .email(entity.getCompanyUserEmails())
//                .user(entity.getUser().getId())
                .roles(entity.getRole())
                .build();
    }

    @Override
    public void updateEntityFromDto(CompanyUserResponse request, @MappingTarget CompanyUser entity) {
//        entity.setRole(request.getRole());
    }

    @Override
    public CompanyUser toEntity(CompanyUserResponse request) {
        CompanyUser companyUser = CompanyUser.builder()
//                .user(request.getUser())
//                .role(request.getRole())
                .build();

//        companyUser.company.
//        Company.builder().id(request.getCompany())

        return companyUser;
    }
}
