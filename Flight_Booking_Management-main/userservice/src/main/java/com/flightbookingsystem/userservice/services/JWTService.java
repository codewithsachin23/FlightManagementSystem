package com.flightbookingsystem.userservice.services;

import com.flightbookingsystem.userservice.model.Users;
import com.flightbookingsystem.userservice.repository.TokenRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.function.Function;

@RequiredArgsConstructor
@Service
@Slf4j
public class JWTService {

    @Value("${application.security.jwt.secret-key}")
    private String secretKey;

    @Value("${application.security.jwt.access-token-expiration}")
    private long accessTokenExpire;

    @Value("${application.security.jwt.refresh-token-expiration}")
    private long refreshTokenExpire;

    private final TokenRepository tokenRepository;

    public String extractUsername(String token) {
        log.debug("Extracting username from token.");
        return extractClaim(token, Claims::getSubject);
    }

    public String extractRole(String token) {
        log.debug("Extracting role from token.");
        Claims claims = extractAllClaims(token);
        return claims.get("role", String.class);
    }

    public boolean isValid(String token, UserDetails userDetails) {
        log.debug("Validating access token for user: {}", userDetails.getUsername());
        String username = extractUsername(token);
        boolean validToken = tokenRepository
                .findByAccessToken(token)
                .map(t -> !t.isLoggedOut())
                .orElse(false);
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token) && validToken;
    }

    public boolean isValidRefreshToken(String token, Users user) {
        log.debug("Validating refresh token for user: {}", user.getUsername());
        String username = extractUsername(token);
        boolean validRefreshToken = tokenRepository
                .findByRefreshToken(token)
                .map(t -> !t.isLoggedOut())
                .orElse(false);

        return (username.equals(user.getUsername())) && !isTokenExpired(token) && validRefreshToken;
    }

    private boolean isTokenExpired(String token) {
        log.debug("Checking if token is expired.");
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public <T> T extractClaim(String token, Function<Claims, T> resolver) {
        Claims claims = extractAllClaims(token);
        return resolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .setSigningKey(getSigninKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public String generateAccessToken(Users user) {
        log.info("Generating access token for user: {}", user.getUsername());
        return generateToken(user, accessTokenExpire);
    }

    public String generateRefreshToken(Users user) {
        log.info("Generating refresh token for user: {}", user.getUsername());
        return generateToken(user, refreshTokenExpire);
    }

    public String generateToken(Users user, long expireTime) {
        log.debug("Building JWT for user: {}", user.getUsername());
        return Jwts.builder()
                .setSubject(user.getUsername())
                .claim("role", user.getRole().name()) // Include role as claim
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expireTime))
                .signWith(getSigninKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    private SecretKey getSigninKey() {
        if (secretKey == null || secretKey.isEmpty()) {
            log.error("Secret key is not initialized.");
            throw new IllegalStateException("Secret key is not initialized properly.");
        }
        byte[] keyBytes = Decoders.BASE64URL.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}