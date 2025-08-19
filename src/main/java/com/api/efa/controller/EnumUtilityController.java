package com.api.efa.controller;

import com.api.efa.service.FileUploadService;
import com.api.efa.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/enum-utility")
@RequiredArgsConstructor
public class EnumUtilityController {

    @Autowired
    private FileUploadService fileUploadService;

    @GetMapping("/enums")
    public ResponseEntity<Map<String, List<String>>> getAllEnums() {
        List<Class<? extends Enum<?>>> enumClasses = Arrays.asList(
                AccountPurpose.class,
                CheckResult.class,
                ContactType.class,
                DocumentStatus.class,
                DocumentType.class,
                FatcaStatus.class,
                Gender.class,
                IdTypes.class,
                IncomeFrequency.class,
                IncomeRange.class,
                Industry.class,
                KycPurpose.class,
                KycType.class,
                KycVerificationStatus.class,
                MaritalStatus.class,
                RiskCategory.class,
                SourceOfWealth.class,
                Title.class,
                TransactionVolume.class,
                TransactionType.class,
                VerificationMethod.class,
                VerificationStatus.class,
                InstrumentType.class
        );

        Map<String, List<String>> allEnums = enumClasses.stream()
                .collect(Collectors.toMap(
                        enumClass -> enumClass.getSimpleName(),
                        enumClass -> Arrays.stream(enumClass.getEnumConstants())
                                .map(Enum::name)
                                .collect(Collectors.toList())
                ));

        return ResponseEntity.ok(allEnums);
    }

    @GetMapping("/preview/{id}/images/{filePath:.+}")
    public ResponseEntity<byte[]> previewImage(@PathVariable UUID id, @PathVariable String filePath) throws IOException {
        filePath = filePath.replaceAll("_", "/");
        String fileExt = FileExtensionValidatorUtil.getFileExtension(filePath);
        if (!FileExtensionValidatorUtil.isAllowedExtension(filePath)){
            return ResponseEntity
                    .ok()
                    .body(null);
        }

        return ResponseEntity
                .ok()
                .contentType(FileExtensionValidatorUtil.getMediaType(fileExt))
                .body(fileUploadService.previewDocumentImage(filePath, fileExt));
    }
}
