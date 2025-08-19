package com.api.efa.service.impl;

import com.api.efa.domain.PhoneNumber;
import com.api.efa.dto.contact.PhoneNumberResponse;
import com.api.efa.repository.PhoneNumberRepository;
import com.api.efa.repository.common.BaseRepository;
import com.api.efa.service.common.BaseService;
import com.api.efa.util.VerificationStatus;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PhoneNumberService extends BaseService<PhoneNumber, UUID, PhoneNumberResponse> {

    private final PhoneNumberRepository phoneNumberRepository;


    protected BaseRepository<PhoneNumber, UUID> getRepository() {
        return phoneNumberRepository;
    }

    public PhoneNumberResponse saveToProfile(PhoneNumberResponse request) {
        PhoneNumberResponse phoneNumberResponse = convertRequestToResponse(request);
        PhoneNumber entity = convertRequestToEntity(request);
        entity.setPhoneNumberVerificationStatus(VerificationStatus.PENDING);

//        // Set the parent relationship
//        if (request.getPhoneNumberUserProfile() != null) {
//            UserProfileResponse userProfileResponse = userProfileService.findByIdAndKeycloakUserId(request.getPhoneNumberUserProfile());
//            UserProfile userProfile = userProfileService.convertToEntity(userProfileResponse);
//            entity.setPhoneNumberUserProfile(userProfile);
//        } else if (request.getPhoneNumberBusinessProfile() != null) {
//            BusinessProfile businessProfile = businessProfileService.convertToEntity(businessProfileService.findByIdToDTO(request.getPhoneNumberBusinessProfile()));
//            entity.setBusinessPhoneNumbersProfile(businessProfile);
//        }

        PhoneNumber savedEntity = getRepository().save(entity);
        return convertEntityToResponse(savedEntity);
    }

    @Transactional
    @Override
    public PhoneNumberResponse update(UUID id, PhoneNumberResponse updateRequest) {
        PhoneNumber existingEntity = getRepository().findById(id).orElseThrow(() -> new EntityNotFoundException("Phone number not found with id: " + id));

//         Update all fields
        existingEntity.setPhoneNumber(updateRequest.getPhoneNumber());
        existingEntity.setDefaultPhoneNumber(updateRequest.isDefaultPhoneNumber());
        existingEntity.setPhoneContactType(updateRequest.getPhoneNumberContactType());

        PhoneNumber updatedEntity = phoneNumberRepository.save(existingEntity);
        return convertToDto(updatedEntity);
    }

//    public Page<PhoneNumberResponse> findAllByPhoneUserProfile(String userProfileId, Pageable pageable) {
//        var profile = userProfileService.findByIdToEntity(UUID.fromString(userProfileId));
//        return phoneNumberRepository.findAllByPhoneNumberUserProfile(profile, pageable).map(this::convertToDto);
//    }

//    public PhoneNumberResponse verifyEmailReferenceAndCode(PhoneNumberResponse phoneNumberRequest) {
//        PhoneNumber existingEntity = phoneNumberRepository.findByVerificationCodeAndVerificationReferenceAndId(
//                phoneNumberRequest.getVerificationCode(),
//                phoneNumberRequest.getVerificationReference(),
//                phoneNumberRequest.getId()
//        ).orElseThrow(() -> new EntityNotFoundException("Phone number not found with id: "));
//        return convertToDto(existingEntity);
//    }

    public PhoneNumber convertRequestToEntity(PhoneNumberResponse request) {
//        return EmailDetail.builder()
        PhoneNumber email = PhoneNumber.builder()
                .phoneNumber(request.getPhoneNumber())
                .isDefaultPhoneNumber(request.isDefaultPhoneNumber())
                .phoneContactType(request.getPhoneNumberContactType())
                .build();
        if (request.getPhoneNumberVerificationStatus() == null){
            email.setPhoneNumberVerificationStatus(VerificationStatus.PENDING);
        }
        if (request.getId() != null){
            email.setId(request.getId());
        }
//        if (request.getId() != null){
//            email.setEmailUserProfile(userProfileService.convertToEntity(request.getUserProfileResponse()));
//        }
        return email;
    }

    public PhoneNumberResponse convertRequestToResponse(PhoneNumberResponse request) {
        PhoneNumberResponse email = PhoneNumberResponse.builder()
                .phoneNumber(request.getPhoneNumber())
                .isDefaultPhoneNumber(request.isDefaultPhoneNumber())
                .phoneNumberContactType(request.getPhoneNumberContactType())
                .build();
        if (request.getPhoneNumberVerificationStatus() == null){
            email.setPhoneNumberVerificationStatus(VerificationStatus.PENDING);
        }
        if (request.getId() != null){
            email.setId(request.getId());
        }
//        if (request.getId() != null){
//            email.setEmailUserProfile(userProfileService.convertToEntity(request.getUserProfileResponse()));
//        }
        return email;
    }

    protected PhoneNumberResponse convertEntityToResponse(PhoneNumber entity) {
        PhoneNumberResponse builder = PhoneNumberResponse.builder()
                .id(entity.getId())
                .phoneNumber(entity.getPhoneNumber())
                .zipCode(entity.getZipCode())
                .isDefaultPhoneNumber(entity.isDefaultPhoneNumber())
                .phoneNumberContactType(entity.getPhoneContactType())
                .phoneNumberVerificationStatus(entity.getPhoneNumberVerificationStatus())
                .phoneNumberVerificationStatusRemarks(entity.getPhoneNumberVerificationStatusRemarks()).build();

//        // Add parent info without circular references
//        if (entity.getPhoneNumberUserProfile() != null) {
//            UserProfile userProfile = entity.getPhoneNumberUserProfile();
//            builder.setPhoneNumberUserProfile(
//                    userProfile.getId());
//        }
//
//        if (entity.getBusinessPhoneNumbersProfile() != null) {
//            BusinessProfile businessProfile = entity.getBusinessPhoneNumbersProfile();
//                    builder.setPhoneNumberBusinessProfile(businessProfile.getId());
//        }

        return builder;
    }

    @Override
    public PhoneNumber convertToEntity(PhoneNumberResponse phoneNumberResponse) throws UnsupportedOperationException{

        PhoneNumber entity = PhoneNumber.builder()
                .id(phoneNumberResponse.getId())
                .phoneNumber(phoneNumberResponse.getPhoneNumber())
                .zipCode(phoneNumberResponse.getZipCode())
                .isDefaultPhoneNumber(phoneNumberResponse.isDefaultPhoneNumber())
                .phoneContactType(phoneNumberResponse.getPhoneNumberContactType())
                .phoneNumberVerificationStatus(phoneNumberResponse.getPhoneNumberVerificationStatus())
                .phoneNumberVerificationStatusRemarks(phoneNumberResponse.getPhoneNumberVerificationStatusRemarks())
//                .phoneNumberVerificationStatus(phoneNumberResponse.getPhoneNumberVerificationStatus() == null ? VerificationStatus.PENDING : phoneNumberResponse.getPhoneNumberVerificationStatus())
//                .phoneNumberUserProfile(phoneNumberResponse.getPhoneNumberUserProfile() == null ? null :  userProfileService.convertToEntity(phoneNumberResponse.getUserProfileResponse()))
//                .businessPhoneNumbersProfile(phoneNumberResponse.getPhoneNumberBusinessProfile() == null ? null : businessProfileService.convertToEntity(phoneNumberResponse.getBusinessProfileResponse()))
                .build();

//        if (phoneNumberResponse.getPhoneNumberUserProfile() != null) {
//            var userProfile = userProfileService.findByIdToEntity(phoneNumberResponse.getPhoneNumberUserProfile());
//            entity.setPhoneNumberUserProfile(userProfile);
//        }
//        if (phoneNumberResponse.getPhoneNumberBusinessProfile() != null) {
//            entity.setBusinessPhoneNumbersProfile(businessProfileService.convertToEntity(businessProfileService.findByIdToDTO(phoneNumberResponse.getPhoneNumberBusinessProfile())));
//        }
        return entity;
    }

    @Override
    public PhoneNumberResponse convertToDto(PhoneNumber entity) {
        PhoneNumberResponse detailResponse = PhoneNumberResponse.builder()
                        .id(entity.getId())
                        .phoneNumber(entity.getPhoneNumber())
                        .zipCode(entity.getZipCode())
                        .isDefaultPhoneNumber(entity.isDefaultPhoneNumber())
                        .phoneNumberContactType(entity.getPhoneContactType())
                        .phoneNumberVerificationStatus(entity.getPhoneNumberVerificationStatus())
                        .phoneNumberVerificationStatusRemarks(entity.getPhoneNumberVerificationStatusRemarks())
                        .verificationCode(entity.getVerificationCode())
                        .verificationReference(entity.getVerificationReference())
                        .build();
//        if (entity.getPhoneNumberUserProfile() != null){
//            detailResponse.setPhoneNumberUserProfile(entity.getPhoneNumberUserProfile().getId());
//        }
//        if (entity.getBusinessPhoneNumbersProfile() != null){
//            detailResponse.setPhoneNumberBusinessProfile(entity.getBusinessPhoneNumbersProfile().getId());
//        }
        return detailResponse;
    }


//    public List<PhoneNumberResponse> findByUserProfileId(UUID userProfileId) {
//        // Implementation to find by user profile ID
//        return phoneNumberRepository.findByPhoneNumberUserProfileId(userProfileId)
//                .stream()
//                .map(this::convertEntityToListResponse)
//                .collect(Collectors.toList());
//    }
//
//    public List<PhoneNumberResponse> findByBusinessProfileId(UUID businessProfileId) {
//        // Implementation to find by business profile ID
//        return phoneNumberRepository.findByBusinessPhoneNumbersProfileId(businessProfileId)
//                .stream()
//                .map(this::convertEntityToListResponse)
//                .collect(Collectors.toList());
//    }

    private PhoneNumberResponse convertEntityToListResponse(PhoneNumber entity) {
        return PhoneNumberResponse.builder()
                .id(entity.getId())
                .phoneNumber(entity.getPhoneNumber())
                .isDefaultPhoneNumber(entity.isDefaultPhoneNumber())
                .phoneNumberContactType(entity.getPhoneContactType())
                .phoneNumberVerificationStatus(entity.getPhoneNumberVerificationStatus())
                .phoneNumberVerificationStatusRemarks(entity.getPhoneNumberVerificationStatusRemarks())
                .build();
    }
}
