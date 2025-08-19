package com.api.efa.mapper;

import com.api.efa.controller.BaseMapper;
import com.api.efa.domain.Company;
import com.api.efa.domain.User;
import com.api.efa.dto.company.CompanyRequest;
import com.api.efa.dto.user.UserKycDto;
import com.api.efa.dto.user.UserKycRequest;
import com.api.efa.dto.user.UserKycResponse;
import com.api.efa.util.KycStatus;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Mapper for converting between User entities and DTOs.
 */
@Mapper(componentModel = "spring")
@Component
public class UserMapper implements BaseMapper<User, UserKycDto> {

    public UserKycResponse toUserKycResponse(User user) {
        return UserKycResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
//                .riskProfile(user.get())
//                .status(user.getKycStatus())
//                .verifiedAt(user.getKycVerifiedAt())
//                .submittedAt(user.getKycSubmittedAt())
                .build();
    }

    @Override
    public User toEntity(UserKycDto request) {
        return User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
//                .createdAt(Instant.now())
//                .updatedAt(Instant.now())
//                .deleted(false)
//                .active(true)
                .build();
    }

    @Override
    public UserKycDto toDto(User enity){
        return UserKycDto.builder()
                .id(enity.getId())
                .firstName(enity.getFirstName())
                .lastName(enity.getLastName())
                .email(enity.getEmail())
                .phoneNumber(enity.getPhoneNumber())
                .build();
    }

    @Override
    public void updateEntityFromDto(UserKycDto request, @MappingTarget User entity) {

    }

    public UserKycDto toUserKycDto(User user) {
        return UserKycDto.builder()
//                .id(user.getUserId())
//                .fullName(user.getFullName())
//                .email(user.getUsername())
                .phoneNumber(user.getPhoneNumber())
//                .riskProfile(user.getRiskProfile())
//                .kycStatus(user.getKycStatus())
                .build();
    }

    public LocalDate mapDate(String dateString) {
        if (dateString == null || dateString.trim().isEmpty()) {
            return null;
        }
        return LocalDate.parse(dateString, DateTimeFormatter.ISO_LOCAL_DATE);
    }

    public String mapDate(LocalDate date) {
        if (date == null) {
            return null;
        }
        return date.format(DateTimeFormatter.ISO_LOCAL_DATE);
    }

    public String mapInstant(Instant instant) {
        if (instant == null) {
            return null;
        }
        return instant.toString();
    }
}
