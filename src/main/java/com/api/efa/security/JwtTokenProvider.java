//package com.api.efa.security;
//
//import io.jsonwebtoken.*;
//import io.jsonwebtoken.security.Keys;
//import io.jsonwebtoken.security.SignatureException;
//import jakarta.annotation.PostConstruct;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.GrantedAuthority;
//import org.springframework.security.core.authority.SimpleGrantedAuthority;
//import org.springframework.security.core.userdetails.User;
//import org.springframework.stereotype.Component;
//
//import java.security.Key;
//import java.util.Arrays;
//import java.util.Collection;
//import java.util.Date;
//import java.util.stream.Collectors;
//
///**
// * JWT token provider for handling token generation and validation.
// */
//@Slf4j
//@Component
//public class JwtTokenProvider {
//
//    private static final String AUTHORITIES_KEY = "auth";
//    private static final String TOKEN_TYPE = "Bearer";
//    private static final long ACCESS_TOKEN_VALIDITY = 24 * 60 * 60 * 1000; // 24 hours
//    private static final long REFRESH_TOKEN_VALIDITY = 7 * 24 * 60 * 60 * 1000; // 7 days
//
//    @Value("${app.jwt.secret}")
//    private String secretKey;
//
//    private Key key;
//
//    @PostConstruct
//    public void init() {
//        this.key = Keys.hmacShaKeyFor(secretKey.getBytes());
//    }
//
//    /**
//     * Create an access token for the specified user.
//     *
//     * @param authentication the authentication object
//     * @return the JWT token
//     */
//    public String createAccessToken(Authentication authentication) {
//        return createToken(authentication, ACCESS_TOKEN_VALIDITY);
//    }
//
//    /**
//     * Create a refresh token for the specified user.
//     *
//     * @param authentication the authentication object
//     * @return the refresh token
//     */
//    public String createRefreshToken(Authentication authentication) {
//        return createToken(authentication, REFRESH_TOKEN_VALIDITY);
//    }
//
//    private String createToken(Authentication authentication, long validityInMillis) {
//        String authorities = authentication.getAuthorities().stream()
//                .map(GrantedAuthority::getAuthority)
//                .collect(Collectors.joining(","));
//
//        long now = System.currentTimeMillis();
//        Date validity = new Date(now + validityInMillis);
//
//        return Jwts.builder()
//                .setSubject(authentication.getName())
//                .claim(AUTHORITIES_KEY, authorities)
//                .signWith(key, SignatureAlgorithm.HS512)
//                .setExpiration(validity)
//                .compact();
//    }
//
//    /**
//     * Get authentication from the token.
//     *
//     * @param token the JWT token
//     * @return the authentication object
//     */
//    public Authentication getAuthentication(String token) {
//        Claims claims = Jwts.parserBuilder()
//                .setSigningKey(key)
//                .build()
//                .parseClaimsJws(token)
//                .getBody();
//
//        Collection<? extends GrantedAuthority> authorities =
//                Arrays.stream(claims.get(AUTHORITIES_KEY).toString().split(","))
//                        .filter(auth -> !auth.trim().isEmpty())
//                        .map(SimpleGrantedAuthority::new)
//                        .collect(Collectors.toList());
//
//        User principal = new User(claims.getSubject(), "", authorities);
//
//        return new UsernamePasswordAuthenticationToken(principal, token, authorities);
//    }
//
//    /**
//     * Validate the token.
//     *
//     * @param authToken the token to validate
//     * @return true if valid, false otherwise
//     */
//    public boolean validateToken(String authToken) {
//        try {
//            Jwts.parserBuilder()
//                    .setSigningKey(key)
//                    .build()
//                    .parseClaimsJws(authToken);
//            return true;
//        } catch (SignatureException e) {
//            log.error("Invalid JWT signature: {}", e.getMessage());
//        } catch (MalformedJwtException e) {
//            log.error("Invalid JWT token: {}", e.getMessage());
//        } catch (ExpiredJwtException e) {
//            log.error("JWT token is expired: {}", e.getMessage());
//        } catch (UnsupportedJwtException e) {
//            log.error("JWT token is unsupported: {}", e.getMessage());
//        } catch (IllegalArgumentException e) {
//            log.error("JWT claims string is empty: {}", e.getMessage());
//        }
//
//        return false;
//    }
//
//    /**
//     * Get the username from the token.
//     *
//     * @param token the JWT token
//     * @return the username
//     */
//    public String getUsername(String token) {
//        return Jwts.parserBuilder()
//                .setSigningKey(key)
//                .build()
//                .parseClaimsJws(token)
//                .getBody()
//                .getSubject();
//    }
//
//    /**
//     * Get the token type.
//     *
//     * @return the token type
//     */
//    public String getTokenType() {
//        return TOKEN_TYPE;
//    }
//}
