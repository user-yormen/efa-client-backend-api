package com.api.efa.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@Service
public class FileUploadService {
//    private static final String MAIN_DIRECTORY = "MAIN_DIRECTORY";

    @Value("${app.upload.directory}")
    private String MAIN_DIRECTORY;

    public String uploadFile(MultipartFile file, String userProfileId, String fileNameAndExtension) {
        String userDirectoryPath = MAIN_DIRECTORY + File.separator + userProfileId;
        File userDirectory = new File(userDirectoryPath);

        // Create directory if it doesn't exist
        if (!userDirectory.exists() && !userDirectory.mkdirs()) {
            throw new RuntimeException("Could not create directory: " + userDirectoryPath);
        }

        Path filePath = Path.of(userDirectoryPath, fileNameAndExtension);

        // Use try-with-resources to ensure streams are closed
        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("Failed to store file: " + file.getOriginalFilename(), e);
        }

        return userProfileId + "_" + filePath.getFileName();
    }

    public byte[] previewDocumentImage(String filePath, String fileExtension) {
        File file = new File(MAIN_DIRECTORY + File.separator + filePath);

        // Basic checks before proceeding
        if (!file.exists() || file.length() == 0) {
            throw new RuntimeException("File does not exist or is empty: " + file.getAbsolutePath());
        }

        BufferedImage img;
        try {
            if ("pdf".equalsIgnoreCase(fileExtension)) {
                // Render first page of PDF as image
                try (PDDocument document = Loader.loadPDF(file)) {
                    PDFRenderer pdfRenderer = new PDFRenderer(document);
                    img = pdfRenderer.renderImageWithDPI(0, 300); // render first page at 300 DPI
                }
            } else if (isSupportedImageFormat(fileExtension)) {
                // Use FileInputStream to avoid file lock issues
                try (FileInputStream fis = new FileInputStream(file)) {
                    img = ImageIO.read(fis);
                    if (img == null) {
                        throw new IOException("Unsupported image format or corrupted file: " + file.getAbsolutePath());
                    }
                }
            } else {
                throw new RuntimeException("Unsupported file extension for preview: " + fileExtension);
            }

            // Write BufferedImage to byte array
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            // Always use a supported format for output (e.g., "jpg")
            String outputFormat = "pdf".equalsIgnoreCase(fileExtension) ? "jpg" : fileExtension.toLowerCase();
            if (!ImageIO.write(img, outputFormat, baos)) {
                throw new IOException("Could not write image in format: " + outputFormat);
            }
            return baos.toByteArray();

        } catch (IOException e) {
            throw new RuntimeException("Failed to render document image: " + filePath, e);
        }
    }

    // Helper method to check supported image formats
    private boolean isSupportedImageFormat(String ext) {
        String[] supported = {"jpg", "jpeg", "png"};
        for (String s : supported) {
            if (s.equalsIgnoreCase(ext)) return true;
        }
        return false;
    }

    public BufferedImage preview(String fileNameOrPath) {
        File file = new File(MAIN_DIRECTORY+ File.separator + fileNameOrPath);
        if (!file.exists() || !file.isFile()) {
            throw new IllegalArgumentException("Invalid file path: " + fileNameOrPath);
        }

        try {
            return ImageIO.read(file);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read image file: " + fileNameOrPath, e);
        }
    }
}

