package com.prajan.FoodReduction.userservice;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
public class SupabaseStorageService {

    @Value("${supabase.url:}")
    private String supabaseUrl;

    @Value("${supabase.api-key:}")
    private String supabaseApiKey;

    @Value("${supabase.bucket:food-pic}")
    private String bucketName;

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB
    private static final List<String> ALLOWED_CONTENT_TYPES = Arrays.asList(
            "image/jpeg",
            "image/jpg",
            "image/png",
            "image/webp"
    );

    private final RestTemplate restTemplate = new RestTemplate();

    public String uploadImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Image file must not be empty");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("Image file size exceeds the 10MB limit");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("Invalid file type. Only JPEG, PNG, and WebP images are allowed");
        }

        String extension = getFileExtension(file.getOriginalFilename(), contentType);
        String fileName = UUID.randomUUID() + "_" + System.currentTimeMillis() + extension;

        if (supabaseUrl == null || supabaseUrl.isBlank() || supabaseApiKey == null || supabaseApiKey.isBlank()) {
            throw new IllegalStateException("Supabase storage configuration is missing");
        }

        String baseUrl = supabaseUrl.replaceAll("/+$", "");
        String uploadEndpoint = baseUrl + "/storage/v1/object/" + bucketName + "/" + fileName;

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + supabaseApiKey);
            headers.set("apikey", supabaseApiKey);
            headers.setContentType(MediaType.parseMediaType(contentType));

            HttpEntity<byte[]> entity = new HttpEntity<>(file.getBytes(), headers);
            ResponseEntity<String> response = restTemplate.exchange(
                    uploadEndpoint,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            if (response.getStatusCode().is2xxSuccessful()) {
                String publicUrl = baseUrl + "/storage/v1/object/public/" + bucketName + "/" + fileName;
                log.info("Successfully uploaded food image to Supabase Storage: {}", publicUrl);
                return publicUrl;
            } else {
                log.error("Failed to upload image to Supabase Storage. Status: {}, Body: {}",
                        response.getStatusCode(), response.getBody());
                throw new RuntimeException("Storage service returned status: " + response.getStatusCode());
            }
        } catch (HttpStatusCodeException ex) {
            log.error("Supabase Storage error: HTTP {} - {}", ex.getStatusCode(), ex.getResponseBodyAsString(), ex);
            throw new RuntimeException("Supabase Storage upload failed: " + ex.getResponseBodyAsString(), ex);
        } catch (IOException ex) {
            log.error("Error reading image bytes", ex);
            throw new RuntimeException("Failed to read image data: " + ex.getMessage(), ex);
        } catch (Exception ex) {
            log.error("Unexpected error during image upload", ex);
            throw new RuntimeException("Image upload failed: " + ex.getMessage(), ex);
        }
    }

    private String getFileExtension(String originalFilename, String contentType) {
        if (originalFilename != null && originalFilename.contains(".")) {
            return originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        if ("image/png".equalsIgnoreCase(contentType)) return ".png";
        if ("image/webp".equalsIgnoreCase(contentType)) return ".webp";
        return ".jpg";
    }
}
