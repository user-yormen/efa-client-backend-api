package com.api.efa.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.HmacAlgorithms;
import org.apache.commons.codec.digest.HmacUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;

import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Utility class for webhook-related operations.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WebhookUtils {

    private final ObjectMapper objectMapper;
    
    /**
     * Generate a secure random secret key for webhook signatures.
     *
     * @return a base64-encoded secret key
     */
    public String generateSecretKey() {
        byte[] key = new byte[32]; // 256 bits
        new java.security.SecureRandom().nextBytes(key);
        return java.util.Base64.getEncoder().encodeToString(key);
    }
    
    /**
     * Generate an HMAC-SHA256 signature for a webhook payload.
     *
     * @param payload   the payload to sign
     * @param secretKey the secret key to use for signing
     * @return the signature as a hexadecimal string
     */
    public String generateSignature(String payload, String secretKey) {
        if (payload == null || secretKey == null || secretKey.trim().isEmpty()) {
            throw new IllegalArgumentException("Payload and secret key must not be null or empty");
        }
        
        try {
            byte[] keyBytes = secretKey.getBytes(StandardCharsets.UTF_8);
            byte[] payloadBytes = payload.getBytes(StandardCharsets.UTF_8);
            
            // Calculate HMAC-SHA256 hash
            byte[] hmac = new HmacUtils(HmacAlgorithms.HMAC_SHA_256, keyBytes).hmac(payloadBytes);
            
            // Convert to hex string
            return bytesToHex(hmac);
        } catch (Exception e) {
            log.error("Error generating webhook signature", e);
            throw new RuntimeException("Failed to generate webhook signature", e);
        }
    }
    
    /**
     * Verify a webhook signature.
     *
     * @param payload      the payload that was signed
     * @param signature    the signature to verify
     * @param secretKey    the secret key used for signing
     * @return true if the signature is valid, false otherwise
     */
    public boolean verifySignature(String payload, String signature, String secretKey) {
        if (payload == null || signature == null || secretKey == null) {
            return false;
        }
        
        String expectedSignature = generateSignature(payload, secretKey);
        return constantTimeEquals(expectedSignature, signature);
    }
    
    /**
     * Serialize an object to JSON string.
     *
     * @param payload the object to serialize
     * @return the JSON string representation of the object
     * @throws RuntimeException if serialization fails
     */
    public String serializePayload(Object payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            log.error("Error serializing webhook payload", e);
            throw new RuntimeException("Failed to serialize webhook payload", e);
        }
    }
    
    /**
     * Deserialize a JSON string to an object of the specified type.
     *
     * @param <T>     the type of the object to deserialize to
     * @param payload the JSON string to deserialize
     * @param type    the class of the object to deserialize to
     * @return the deserialized object
     * @throws RuntimeException if deserialization fails
     */
    public <T> T deserializePayload(String payload, Class<T> type) {
        try {
            return objectMapper.readValue(payload, type);
        } catch (JsonProcessingException e) {
            log.error("Error deserializing webhook payload", e);
            throw new RuntimeException("Failed to deserialize webhook payload", e);
        }
    }
    
    /**
     * Serialize HTTP headers to a string representation.
     *
     * @param headers the HTTP headers to serialize
     * @return a string representation of the headers
     */
    public String serializeHeaders(HttpHeaders headers) {
        if (headers == null || headers.isEmpty()) {
            return "{}";
        }
        
        try {
            Map<String, String> headerMap = headers.entrySet().stream()
                    .collect(Collectors.toMap(
                            Map.Entry::getKey,
                            entry -> String.join(", ", entry.getValue())
                    ));
            return objectMapper.writeValueAsString(headerMap);
        } catch (JsonProcessingException e) {
            log.error("Error serializing headers", e);
            return "{}";
        }
    }
    
    /**
     * Validate a webhook URL.
     *
     * @param url the URL to validate
     * @return true if the URL is valid and uses HTTPS, false otherwise
     */
    public boolean isValidWebhookUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            return false;
        }
        
        try {
            URL parsedUrl = new URL(url);
            
            // Only allow HTTPS for security
            if (!"https".equals(parsedUrl.getProtocol())) {
                log.warn("Webhook URL must use HTTPS: {}", url);
                return false;
            }
            
            // Validate host and port
            String host = parsedUrl.getHost();
            if (host == null || host.trim().isEmpty()) {
                return false;
            }
            
            // Additional validation can be added here (e.g., blacklisted domains)
            
            return true;
            
        } catch (MalformedURLException e) {
            log.warn("Invalid webhook URL: {}", url, e);
            return false;
        }
    }
    
    /**
     * Convert a byte array to a hexadecimal string.
     *
     * @param bytes the byte array to convert
     * @return the hexadecimal string representation
     */
    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
    
    /**
     * Compare two strings in constant time to prevent timing attacks.
     *
     * @param a the first string
     * @param b the second string
     * @return true if the strings are equal, false otherwise
     */
    private boolean constantTimeEquals(String a, String b) {
        if (a == null || b == null) {
            return false;
        }
        
        if (a.length() != b.length()) {
            return false;
        }
        
        int result = 0;
        for (int i = 0; i < a.length(); i++) {
            result |= a.charAt(i) ^ b.charAt(i);
        }
        
        return result == 0;
    }
}
