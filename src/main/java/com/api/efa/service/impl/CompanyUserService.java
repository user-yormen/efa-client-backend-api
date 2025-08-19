package com.api.efa.service.impl;

import com.api.efa.domain.Company;
import com.api.efa.domain.CompanyUser;
import com.api.efa.domain.User;
import com.api.efa.dto.companyuser.CompanyUserRequest;
import com.api.efa.dto.companyuser.CompanyUserResponse;
import com.api.efa.exception.DuplicateResourceException;
import com.api.efa.exception.NotFoundException;
import com.api.efa.repository.CompanyUserRepository;
import com.api.efa.repository.common.BaseRepository;
import com.api.efa.service.common.BaseService;
import com.api.efa.util.CompanyRole;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class CompanyUserService extends BaseService<CompanyUser, String, CompanyUserResponse> {

    private final CompanyUserRepository companyUserRepository;

//    getRepository
    @Override
    protected BaseRepository<CompanyUser, String> getRepository() {
        return companyUserRepository;
    }

//    public CompanyUserService(CompanyUserRepository repository) {
//        super(repository, "CompanyUser");
//        this.companyUserRepository = repository;
//    }

    public CompanyUser findById(String id) {
        return companyUserRepository.findById(id).orElseThrow(() -> new NotFoundException("Company user not found"));
    }

    public CompanyUser findByLogin() {
        String KeycloakId = getAuthenticationPrincipal().getName();
        return companyUserRepository.findByKeycloakUserId(KeycloakId).orElseThrow(() -> new NotFoundException("Company user not found"));
    }

    public Page<CompanyUser> findByUserByCompany(String id, Pageable pageable) {
        return companyUserRepository.findAllByCompanyId(id, pageable);
    }

    public Page<CompanyUser> paginatedUser(Pageable pageable) {
        return companyUserRepository.findAll(pageable);
    }

    public CompanyUser create(CompanyUser entity) {
//        if (companyUserRepository.existsByUserIdAndCompanyId(entity.getUser().getId(), entity.getCompany().getId())) {
//            throw new DuplicateResourceException("Duplicate company user");
//        }
        return companyUserRepository.save(entity);
    }


    public CompanyUser update(String id, CompanyUserRequest entity) {
        if(!companyUserRepository.existsById(id)) {
            throw new NotFoundException("Company user not found");
        }
        return saveEntity(convertFromRequestToEntity(entity));
    }

    public void delete(String id) {
        if(!companyUserRepository.existsById(id)) {
            throw new NotFoundException("Company user not found");
        }
        companyUserRepository.delete(findById(id));
    }

    @Override
    public CompanyUser convertToEntity(CompanyUserResponse dto){
        CompanyUser companyUser = CompanyUser.builder()
//                .company(Company.builder().id(dto.getCompany()).build())
//                .user(User.builder().id(dto.getUser()).build())
                .role(dto.getRoles())
                .build();
        // Manually set the ID if needed
        companyUser.setId(dto.getId());

        if (dto.getCompany() != null) {
            Company company = new Company();
            company.setId(dto.getCompany());
            companyUser.setCompany(company);
        }

        User user = new User();
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        if (dto.getUser() != null) {
            user.setId(dto.getUser());
//            companyUser.setUser(user);
        }
        return companyUser;

//        return CompanyUser.builder()
//                .id(dto.getId())
//                .company(Company.builder().id(dto.getCompany()).build())
//                .user(User.builder().id(dto.getUser()).build())
//                .role(dto.getRole())
//                .build();
    }

    @Override
    public CompanyUserResponse convertToDto(CompanyUser entity){
        return CompanyUserResponse.builder()
                .id(entity.getId())
                .company(entity.getCompany().getId())
                .firstName(entity.getFirstName())
                .lastName(entity.getLastName())

                .roles(entity.getRole())
                .build();
    }

    public CompanyUser convertFromRequestToEntity(CompanyUserRequest request) {
        CompanyUser entity = CompanyUser.builder()
                .role(request.getRole())
                .build();

        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());

        if(request.getId() != null) {
            entity.setId(request.getId());
        }

        if (request.getCompany() != null) {
            Company company = new Company();
            company.setId(request.getCompany());
            entity.setCompany(company);
        }
        if (request.getUser() != null) {
            user.setId(request.getUser());
//            entity.setUser(user);
        }
        return entity;
    }

}
