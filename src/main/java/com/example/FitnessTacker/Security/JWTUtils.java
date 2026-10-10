package com.example.FitnessTacker.Security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;

import javax.crypto.SecretKey;
import java.security.Key;
import java.util.Date;
import java.util.List;


@Component
public class JWTUtils {

    @Value("${fittrack.jwt.secret-base64}")
    private String jwtSecret;

    @Value("${fittrack.jwt.expiration-ms:172800000}")
    private long jwtExpirationMs;

    public String getJwtFromHeader(HttpServletRequest request){
        String bearerToken = request.getHeader("Authorization");
        if(bearerToken != null && bearerToken.startsWith("Bearer "))
            return bearerToken.substring(7);
        return null;
    }

    public String generateToken(String userId , String role){
        return Jwts.builder()
                .subject(userId)
                .claim("roles" , List.of((role )))
                .issuedAt(new Date())
                .expiration(new Date( new Date().getTime() + jwtExpirationMs))
                .signWith(key())
                .compact();
    }

    public boolean validateJwtToken( String token){
        try{
            Jwts.parser().verifyWith((SecretKey) key()).build()
                    .parseSignedClaims(token);
            return true;
        }catch (Exception ignored){
            // Invalid or expired tokens are treated as unauthenticated.
        }
        return false;
    }

    private Key key(){
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
    }


    public String getUserIdFromToken(String jwt) {
        return Jwts.parser().verifyWith((SecretKey) key()).build()
                .parseSignedClaims(jwt).getPayload().getSubject();
    }


    public Claims getAllClaims(String jwt) {
        return Jwts.parser().verifyWith((SecretKey) key())
                .build().parseSignedClaims(jwt).getPayload();
    }
}
