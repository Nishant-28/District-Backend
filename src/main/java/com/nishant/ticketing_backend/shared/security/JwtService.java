package com.nishant.ticketing_backend.shared.security;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.workos.WorkOS;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Base64;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class JwtService {

    private final WorkOS workOS;

    public Map<String, Object> validateToken(String token) {
        try {
            return decodeJWT(token);
        } catch(Exception e) {
            throw new RuntimeException("Invalid token");
        }
    }

    private Map<String, Object> decodeJWT(String token) {
        try {
            String[] newTokenArray = token.split("\\.");
            if (newTokenArray.length != 3) throw new RuntimeException("Invalid token");

            String payload = new String(Base64.getUrlDecoder().decode(newTokenArray[1]));
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.readValue(
                    payload,
                    new TypeReference<Map<String, Object>>() {
                    }
            );
        } catch (Exception e) {
            throw new RuntimeException("Invalid token while decoding");
        }
    }

    public String getUserIdFromToken(String token) {
        Map<String, Object> claims = validateToken(token);
        return (String) claims.get("sub"); // 'sub' is standard JWT claim for user ID
    }
}
