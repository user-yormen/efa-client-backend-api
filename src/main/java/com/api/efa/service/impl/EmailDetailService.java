package com.api.efa.service.impl;

import com.api.efa.domain.EmailDetail;
import com.api.efa.dto.contact.EmailDetailRequest;
import com.api.efa.dto.contact.EmailDetailResponse;
import com.api.efa.repository.EmailDetailRepository;
import com.api.efa.repository.common.BaseRepository;
import com.api.efa.service.common.BaseService;
import com.api.efa.util.VerificationStatus;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.hibernate.LazyInitializationException;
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
public class EmailDetailService extends BaseService<EmailDetail, String, EmailDetailResponse> {

    private final EmailDetailRepository emailDetailRepository;

    @Override
    protected BaseRepository<EmailDetail, String> getRepository() {
        return emailDetailRepository;
    }

    public EmailDetailResponse saveToProfile(EmailDetailRequest request) {
        EmailDetailResponse emailDetailResponse = convertRequestToResponse(request);
        EmailDetail entity = convertRequestToEntity(request);
        entity.setEmailDetailVerificationStatus(VerificationStatus.PENDING);

//        // Set the parent relationship
//        if (request.getUserProfileId() != null) {
//            UserProfileResponse userProfileResponse = userProfileService.findByIdAndKeycloakUserId(request.getUserProfileId());
//            UserProfile userProfile = userProfileService.convertToEntity(userProfileResponse);
//            entity.setEmailUserProfile(userProfile);
//        } else if (request.getBusinessProfileId() != null) {
//            BusinessProfile businessProfile = businessProfileService.convertToEntity(businessProfileService.findByIdToDTO(request.getBusinessProfileId()));
//            entity.setBusinessEmailDetailsProfile(businessProfile);
//        }

        EmailDetail savedEntity = getRepository().save(entity);
        return convertEntityToResponse(savedEntity);
    }

    @Transactional
    @Override
    public EmailDetailResponse update(String id, EmailDetailResponse updateRequest) {
        EmailDetail existingEntity = getRepository().findById(id)
                .orElseThrow(() -> new EntityNotFoundException("EmailDetail not found with id: " + id));

//         Update all fields
        if (updateRequest.getEmail() != null && existingEntity.getEmail() != updateRequest.getEmail()) {
            existingEntity.setEmailDetailVerificationStatus(VerificationStatus.PENDING);
        }
        existingEntity.setEmail(updateRequest.getEmail());
        existingEntity.setDefaultEmail(updateRequest.isDefaultEmail());
        existingEntity.setEmailContactType(updateRequest.getEmailContactType());


        EmailDetail updatedEntity = getRepository().save(existingEntity);
        return convertToDto(updatedEntity);
    }

//    public Page<EmailDetailResponse> findAllByEmailUserProfile(String userProfileId, Pageable pageable) {
//        var profile = userProfileService.findByIdToEntity(UUID.fromString(userProfileId));
//        return emailDetailRepository.findAllByEmailUserProfile(profile, pageable).map(this::convertToDto);
//    }

//    public EmailDetailResponse verifyEmailReferenceAndCode(EmailDetailRequest emailDetailRequest) {
//        EmailDetail existingEntity = emailDetailRepository.findByVerificationCodeAndVerificationReferenceAndId(
//                emailDetailRequest.getVerificationCode(),
//                emailDetailRequest.getVerificationReference(),
//                emailDetailRequest.getId()
//        ).orElseThrow(() -> new EntityNotFoundException("EmailDetail not found with id: "));
//        return convertToDto(existingEntity);
//    }

    public EmailDetail convertRequestToEntity(EmailDetailRequest request) {
//        return EmailDetail.builder()
        EmailDetail email = EmailDetail.builder()
                .email(request.getEmail())
                .isDefaultEmail(request.isDefaultEmail())
                .emailContactType(request.getEmailContactType())
                .build();
        if (request.getEmailDetailVerificationStatus() == null){
            email.setEmailDetailVerificationStatus(VerificationStatus.PENDING);
        }
        if (request.getId() != null){
            email.setId(request.getId());
        }
//        if (request.getId() != null){
//            email.setEmailUserProfile(userProfileService.convertToEntity(request.getUserProfileResponse()));
//        }
        return email;
    }

    public EmailDetailResponse convertRequestToResponse(EmailDetailRequest request) {
        EmailDetailResponse email = EmailDetailResponse.builder()
                .email(request.getEmail())
                .isDefaultEmail(request.isDefaultEmail())
                .emailContactType(request.getEmailContactType())
                .build();
        if (request.getEmailDetailVerificationStatus() == null){
            email.setEmailDetailVerificationStatus(VerificationStatus.PENDING);
        }
        if (request.getId() != null){
            email.setId(request.getId());
        }
//        if (request.getId() != null){
//            email.setEmailUserProfile(userProfileService.convertToEntity(request.getUserProfileResponse()));
//        }
        return email;
    }

    protected EmailDetailResponse convertEntityToResponse(EmailDetail entity) {
        EmailDetailResponse.EmailDetailResponseBuilder builder = EmailDetailResponse.builder()
                .id(entity.getId())
                .email(entity.getEmail())
                .isDefaultEmail(entity.isDefaultEmail())
                .emailContactType(entity.getEmailContactType())
                .emailDetailVerificationStatus(entity.getEmailDetailVerificationStatus())
                .emailDetailVerificationStatusRemarks(entity.getEmailDetailVerificationStatusRemarks());

        // Add parent info without circular references
//        if (entity.getEmailUserProfile() != null) {
//            UserProfile userProfile = null;
//            if (entity.getEmailUserProfile() != null) {
//                try {
////            UserProfile userProfile = entity.getEmailUserProfile();
//
////            UserProfile userProfile = entity.getEmailUserProfile();
//                    userProfile = entity.getEmailUserProfile();
//                    builder.userProfile(EmailDetailResponse.UserProfileSummary.builder()
//                            .id(userProfile.getId())
//                            .firstName(userProfile.getBasicDetails().getFirstName())
//                            .lastName(userProfile.getBasicDetails().getLastName())
//                            .keycloakId(userProfile.getKeycloakUserId())
//                            .build());
//                } catch (LazyInitializationException e) {
//                    // ignore
//                    System.out.println(e.getMessage());
//                }
//            }
//
//        }
//
//        if (entity.getBusinessEmailDetailsProfile() != null) {
//            BusinessProfile businessProfile = entity.getBusinessEmailDetailsProfile();
//            builder.businessProfile(EmailDetailResponse.BusinessProfileSummary.builder()
//                    .id(businessProfile.getId())
//                    .businessName(businessProfile.getBusinessName())
//                    .keycloakId(businessProfile.getKeycloakBusinessId())
//                    .build());
//        }

        return builder.build();
    }

    @Override
    public EmailDetail convertToEntity(EmailDetailResponse emailDetailResponse) throws UnsupportedOperationException{
        EmailDetail emailEntity = EmailDetail.builder()
                .id(emailDetailResponse.getId())
                .email(emailDetailResponse.getEmail())
                .isDefaultEmail(emailDetailResponse.isDefaultEmail())
                .emailContactType(emailDetailResponse.getEmailContactType())
                .emailDetailVerificationStatus(emailDetailResponse.getEmailDetailVerificationStatus() == null ? VerificationStatus.PENDING : emailDetailResponse.getEmailDetailVerificationStatus())
//                .emailUserProfile(emailDetailResponse.getUserProfileResponse() == null ? null : userProfileService.convertToEntity(emailDetailResponse.getUserProfileResponse()))
//                .businessEmailDetailsProfile(emailDetailResponse.getBusinessProfileResponse() == null ? null : businessProfileService.convertToEntity(emailDetailResponse.getBusinessProfileResponse()))
                .build();

//        if (emailDetailResponse.getUserProfileId() != null) {
//            var userProfile = userProfileService.findByIdToEntity(emailDetailResponse.getUserProfileId());
//            emailEntity.setEmailUserProfile(userProfile);
//        }
//        if (emailDetailResponse.getBusinessProfileId() != null) {
//            emailEntity.setBusinessEmailDetailsProfile(businessProfileService.convertToEntity(businessProfileService.findByIdToDTO(emailDetailResponse.getBusinessProfileId())));
//        }
//
        return emailEntity;
    }

    @Override
    public EmailDetailResponse convertToDto(EmailDetail entity) {
//        return new EmailDetailResponse(
        EmailDetailResponse emailDetailResponse = EmailDetailResponse.builder().
                id(entity.getId()).
                email(entity.getEmail()).
                isDefaultEmail(entity.isDefaultEmail()).
                emailContactType(entity.getEmailContactType()).
                emailDetailVerificationStatus(entity.getEmailDetailVerificationStatus()).
                emailDetailVerificationStatusRemarks(entity.getEmailDetailVerificationStatusRemarks()).
                verificationCode(entity.getVerificationCode()).
                verificationReference(entity.getVerificationReference()).
//                userProfileId(entity.getEmailUserProfile() != null ? entity.getEmailUserProfile().getId() : null).
//                businessProfileId(entity.getBusinessEmailDetailsProfile() != null ? entity.getBusinessEmailDetailsProfile().getId() : null).
                build();

//        if (entity.getEmailUserProfile() != null){
//            emailDetailResponse.setUserProfileResponse(userProfileService.convertToDto(entity.getEmailUserProfile()));
//        }
//        if (entity.getBusinessEmailDetailsProfile() != null){
//            emailDetailResponse.setBusinessProfileResponse(businessProfileService.convertToDto(entity.getBusinessEmailDetailsProfile()));
//        }
        return emailDetailResponse;
    }


//    public List<EmailDetailListResponse> findByUserProfileId(UUID userProfileId) {
//        // Implementation to find by user profile ID
//        return emailDetailRepository.findByEmailUserProfileId(userProfileId)
//                .stream()
//                .map(this::convertEntityToListResponse)
//                .collect(Collectors.toList());
//    }

//    public List<EmailDetailListResponse> findByBusinessProfileId(UUID businessProfileId) {
//        // Implementation to find by business profile ID
//        return emailDetailRepository.findByBusinessEmailDetailsProfileId(businessProfileId)
//                .stream()
//                .map(this::convertEntityToListResponse)
//                .collect(Collectors.toList());
//    }

//    private EmailDetailListResponse convertEntityToListResponse(EmailDetail entity) {
//        return EmailDetailListResponse.builder()
//                .id(entity.getId())
//                .email(entity.getEmail())
//                .isDefaultEmail(entity.isDefaultEmail())
//                .emailContactType(entity.getEmailContactType())
//                .emailDetailVerificationStatus(entity.getEmailDetailVerificationStatus())
//                .emailDetailVerificationStatusRemarks(entity.getEmailDetailVerificationStatusRemarks())
//                .build();
//    }
}
