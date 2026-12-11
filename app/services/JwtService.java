package services;

import com.auth0.jwt.algorithms.Algorithm;
import com.typesafe.config.Config;
import java.util.Date;
import models.User;
import javax.inject.Inject;
import javax.inject.Singleton;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.exceptions.JWTVerificationException;

import com.auth0.jwt.JWT;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Singleton
public class JwtService {
    private final Algorithm algorithm;
    private final long expiryMinutes; 
    private final JWTVerifier verifier;
    
    private final Set<String> revoked = ConcurrentHashMap.newKeySet();
    
    @Inject 
    public JwtService(Config config){
        String secret = config.getString("jwt.secret");
        this.algorithm = Algorithm.HMAC256(secret);
        this.expiryMinutes = config.getLong("jwt.expiryMinutes");
        this.verifier = JWT.require(algorithm).build();
    }

    public String createToken(User user){
        Date expires = new Date(System.currentTimeMillis() + 1000L * 60 * expiryMinutes);
        return JWT.create()
            .withSubject(user.getUsername())
            .withExpiresAt(expires)
            .sign(algorithm);
    }

    
    public void revoke(String token) {
        revoked.add(token);
        System.out.println("Token added to RAM blocklist. Total revoked tokens: " + revoked.size());
    }
    
    
    public Optional<String> getUsername(String token){
        if(token == null || token.isBlank()){
            return Optional.empty();
        }
        if (revoked.contains(token)) return Optional.empty();
        try{
            return Optional.ofNullable(verifier.verify(token).getSubject());
        }catch(JWTVerificationException e){
            return Optional.empty();
        }
    }

}
