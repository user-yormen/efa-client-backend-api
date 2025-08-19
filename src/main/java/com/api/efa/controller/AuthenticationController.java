package com.api.efa.controller;

import com.api.efa.dto.BaseResponse;
import com.api.efa.dto.company.CompanyRequest;
import com.api.efa.service.impl.CompanyService;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthenticationController extends BaseNonCrudController {

    @Autowired
    CompanyService companyService;

    @PostMapping("/register")
    public ResponseEntity<BaseResponse<String>> register(@RequestBody CompanyRequest companyRequest) {
        UserRepresentation user = new UserRepresentation();
        user.setUsername(companyRequest.getEmail());
        user.setEmail(companyRequest.getEmail());
        user.setEnabled(true);
        // Create password credential
        CredentialRepresentation passwordCred = new CredentialRepresentation();
        passwordCred.setType(CredentialRepresentation.PASSWORD);
        user.setCredentials(Collections.singletonList(passwordCred));
        passwordCred.setValue(companyRequest.getPassword());
        passwordCred.setTemporary(false); // Password is permanent
        user.setCredentials(List.of(passwordCred));

        user.setRequiredActions(Collections.emptyList());
        user.setEmailVerified(true);

        user.setFirstName(companyRequest.getFirstName());
        user.setLastName(companyRequest.getLastName());
        Map<String, List<String>> attributes = new java.util.HashMap<>(Map.of(
                "businessName", List.of(companyRequest.getLegalName()),
//                "incorporationDate", List.of(),
                "zipCode", Collections.singletonList(companyRequest.getZipCode()),
                "phoneNumber", Collections.singletonList(companyRequest.getPhoneNumber())
        ));

        user.setAttributes(attributes);

        var data = companyService.createCompany(user, companyRequest);

        return success("User registered successfully");
    }
}
