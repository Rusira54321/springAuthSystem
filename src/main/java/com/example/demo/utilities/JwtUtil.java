package com.example.demo.utilities;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.stereotype.Component;

import java.util.Date;
@Component
public class JwtUtil
{
    private final String SECRET_KEY = "MySuperSecretKey";
    private final long EXPIRATION_TIME = 3600000;
    public String generateToken(String username)
    {
        return Jwts.builder().setSubject(username).setIssuedAt(new Date()).setExpiration(new Date(System.currentTimeMillis()+EXPIRATION_TIME)).signWith(SignatureAlgorithm.HS256,SECRET_KEY).compact();
    }
    public String extractUsername(String token)
    {
        return Jwts.parser().setSigningKey(SECRET_KEY).parseClaimsJwt(token).getBody().getSubject();
    }
    public boolean validateToken(String username,String token)
    {
        return username.equals(extractUsername(token)) && !isTokenExpired(token);
    }
    private boolean isTokenExpired(String token)
    {
        Date expiration = Jwts.parser().setSigningKey(SECRET_KEY).parseClaimsJwt(token).getBody().getExpiration();
        return expiration.before(new Date());
    }
}
