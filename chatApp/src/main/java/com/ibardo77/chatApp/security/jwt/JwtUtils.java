package com.ibardo77.chatApp.security.jwt;


import com.ibardo77.chatApp.security.user.ChatUserDetails;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class JwtUtils {

    @Value("${auth.token.jwtSecret}")
    private String jwtSecret;

    @Value("${auth.token.expirationInMils}")
    private int expirationTime;

    private SecretKey key;


    private SecretKey getSigningKey(){
        if(key == null){
            key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
        }
        return key;
    }

    public String generateTokenForUser(Authentication authentication){
        ChatUserDetails userPrincipal = (ChatUserDetails) authentication.getPrincipal();

        List<String> roles = userPrincipal.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

  return Jwts.builder()
          .subject(userPrincipal.getEmail())
          .claim("id", userPrincipal.getId())
          .claim("roles", roles)
          .issuedAt(new Date())
          .expiration(new Date(System.currentTimeMillis() + expirationTime))
          .signWith(getSigningKey(), Jwts.SIG.HS256)
          .compact();

    }

    public String getUsernameFromToken(String token){
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    public boolean validateToken(String token){
        try {
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token);
            return true;
        }
        catch (JwtException e){
            throw new JwtException("Invalid JWT token: " + e.getMessage());
        }
    }

}
