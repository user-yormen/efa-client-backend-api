package com.api.efa.controller;

import com.api.efa.domain.CompanyUser;
import com.api.efa.dto.BaseResponse;
import com.api.efa.dto.companyuser.CompanyUserRequest;
import com.api.efa.dto.companyuser.CompanyUserResponse;
import com.api.efa.mapper.UserMapper;
import com.api.efa.service.common.BaseService;
import com.api.efa.service.impl.CompanyService;
import com.api.efa.service.impl.CompanyUserService;
import com.api.efa.service.impl.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Slf4j
@RestController
//@RequestMapping("/api/v1/companies/{companyId}/users")
@RequestMapping("/api/v1/company-users")
@Tag(
        name = "Company users",
        description = "APIs for managing companies user"
)
@RequiredArgsConstructor
public class CompanyUserController extends BaseController<CompanyUser, String, CompanyUserResponse> {


    private final CompanyUserService companyUserService;

    @Autowired
    private CompanyService companyService;

    @Override
    protected BaseService<CompanyUser, String, CompanyUserResponse> getService() {
        return companyUserService;
    }

    @GetMapping("/me")
    public ResponseEntity<BaseResponse<CompanyUserResponse>> me() {
        log.debug("REST request to get user by ID: {}", companyService.getAuthenticationPrincipal().getName());
        CompanyUserResponse companyUserResponse = companyUserService.convertToDto(companyUserService.findByLogin());
        return success("User retrieved successfully", companyUserResponse);
    }
}
