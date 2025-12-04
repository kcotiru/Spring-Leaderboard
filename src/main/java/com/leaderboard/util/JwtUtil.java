package com.leaderboard.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtil {

    private static final String HMAC_ALGO = "HmacSHA256";

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration-ms}")
    private long expirationMs;

    public String generateToken(String userId, String username) {
        String header = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
        long now = Instant.now().toEpochMilli();
        long exp = now + expirationMs;
        // Simple pipe-delimited payload, still base64url encoded and signed
        String payload = userId + "|" + username + "|" + exp;

        String headerEncoded = base64UrlEncode(header.getBytes(StandardCharsets.UTF_8));
        String payloadEncoded = base64UrlEncode(payload.getBytes(StandardCharsets.UTF_8));

        String toSign = headerEncoded + "." + payloadEncoded;
        String signature = sign(toSign);
        return toSign + "." + signature;
    }

    public Map<String, Object> validateAndParse(String token) {
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Invalid JWT format");
        }

        String header = parts[0];
        String payload = parts[1];
        String signature = parts[2];

        String computedSignature = sign(header + "." + payload);
        if (!computedSignature.equals(signature)) {
            throw new IllegalArgumentException("Invalid JWT signature");
        }

        String payloadStr = new String(base64UrlDecode(payload), StandardCharsets.UTF_8);
        String[] fields = payloadStr.split("\\|", -1);
        if (fields.length != 3) {
            throw new IllegalArgumentException("Invalid JWT payload");
        }

        String userId = fields[0];
        String username = fields[1];
        long exp;
        try {
            exp = Long.parseLong(fields[2]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid exp in JWT", e);
        }

        if (Instant.now().toEpochMilli() > exp) {
            throw new IllegalArgumentException("JWT expired");
        }

        Map<String, Object> claims = new HashMap<>();
        claims.put("sub", userId);
        claims.put("username", username);
        claims.put("exp", exp);
        return claims;
    }

    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGO);
            SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_ALGO);
            mac.init(secretKeySpec);
            byte[] raw = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return base64UrlEncode(raw);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new IllegalStateException("Failed to sign JWT", e);
        }
    }

    private String base64UrlEncode(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private byte[] base64UrlDecode(String str) {
        return Base64.getUrlDecoder().decode(str);
    }
}



