package com.blog.authapp.Security;

import com.blog.authapp.Entity.Roles;
import com.blog.authapp.Entity.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.Getter;

import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@Service
public class JwtService {
  private final SecretKey secretKey;

  private final long accessTokenValiditySeconds;
  private final long refreshTokenValiditySeconds;

  private final String issuer;

  public JwtService(
         @Value("${security.jwt.secret}") String secretKey,
          @Value("${security.jwt.access-ttl-seconds}")
                    long accessTokenValiditySeconds,@Value("${security.jwt.refresh-ttl-seconds}")
  long refreshTokenValiditySeconds,
                    @Value("${security.jwt.issuer}")
                    String issuer ) {

      if(secretKey==null || secretKey.length()<64){
          throw new IllegalArgumentException("Secret key length must be greater than 64");
      }
      this.secretKey= Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));

      this.accessTokenValiditySeconds = accessTokenValiditySeconds;
      this.refreshTokenValiditySeconds = refreshTokenValiditySeconds;
      this.issuer = issuer;

  }

  // generate tokens that is imp method

    public String generateAccessToken(User user){
      Instant now = Instant.now();
      List<String> roles = user.getRoles()==null ? List.of():
              user.getRoles().stream().map(Roles::getName).toList();
      return Jwts.builder()
              .setId(UUID.randomUUID().toString())
              .setSubject(user.getId().toString())
              .setIssuer(issuer)
              .setIssuedAt(Date.from(now))
              .setExpiration(Date.from(now.plusSeconds(accessTokenValiditySeconds)))
              .addClaims(Map.of(
                      "email",user.getEmail(),
                      "roles",roles,
                      "typ","access"
              ))
              .signWith(secretKey, SignatureAlgorithm.HS512)
              .compact();

    }
    public String generateRefreshToken(User user,String jti)
    {
        Instant now = Instant.now();
        return Jwts.builder()
                .id(jti)
                .subject(user.getId().toString())
                .issuer(issuer)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(refreshTokenValiditySeconds)))
                .claim("typ","refresh")
                .signWith(secretKey,SignatureAlgorithm.HS512)
                .compact();
    }
    public Jws<Claims> parse(String token){
      try{
          return Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token);

      }
      catch(Exception e){
          throw new JwtException("Invalid JWT token");
      }
    }
    public boolean isAccessTokenValid(String token){
        Claims c=parse(token).getPayload();
        return "access".equals(c.get("type"));
    }
    public boolean isRefreshTokenValid(String token){
      Claims c=parse(token).getPayload();
      return "refresh".equals(c.get("type"));
    }
    public UUID getUserId(String token){
      Claims c=parse(token).getPayload();
      return UUID.fromString(c.getSubject());
    }
    public String getJti(String token){
      return parse(token).getPayload().getId();
    }

}
