package com.example.backend.security;

import com.example.backend.model.User;
import com.example.backend.repository.UserRepository;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jose.util.DefaultResourceRetriever;
import com.nimbusds.jose.util.ResourceRetriever;
import com.nimbusds.jose.jwk.source.RemoteJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.proc.ConfigurableJWTProcessor;
import com.nimbusds.jwt.proc.DefaultJWTProcessor;
import com.nimbusds.jose.proc.JWSVerificationKeySelector;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.spec.SecretKeySpec;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Service
public class AuthService {

    private final UserRepository userRepository;

    @Value("${app.google.client-id}")
    private String googleClientId;

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.exp-seconds}")
    private long jwtExpSeconds;

    @Value("${app.jwt.cookie-name}")
    private String cookieName;

    @Value("${app.jwt.cookie-secure:false}")
    private boolean cookieSecure;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User verifyGoogleAndLogin(String idToken, HttpServletResponse response) throws Exception {
        System.out.println("Starting Google OAuth verification...");
        
        JWTClaimsSet claims = verifyGoogleToken(idToken);
        System.out.println("Google token verified successfully");

        String iss = claims.getIssuer();
        if (!"https://accounts.google.com".equals(iss) && !"accounts.google.com".equals(iss)) {
            throw new IllegalArgumentException("Invalid issuer");
        }
        
        System.out.println("Expected client ID: " + googleClientId);
        System.out.println("Received audience: " + claims.getAudience());
        
        if (!claims.getAudience().contains(googleClientId)) {
            throw new IllegalArgumentException("Audience mismatch - Expected: " + googleClientId + ", Received: " + claims.getAudience());
        }
        Boolean emailVerified = (Boolean) claims.getClaim("email_verified");
        if (emailVerified == null || !emailVerified) {
            throw new IllegalArgumentException("Email not verified");
        }

        String googleId = claims.getSubject();
        String email = claims.getStringClaim("email");
        String name  = claims.getStringClaim("name");
        
        System.out.println("Google user info - ID: " + googleId + ", Email: " + email + ", Name: " + name);

        User user = userRepository.findByGoogleId(googleId)
                .map(u -> { u.setEmail(email); if (name != null) u.setUsername(name); return u;})
                .orElse(User.builder().googleId(googleId).email(email).username(name).createdAt(Instant.now()).build());
        
        System.out.println("Saving user to database...");
        user = userRepository.save(user);
        System.out.println("User saved with ID: " + user.getId());

        String jwt = createJwt(user.getId(), email, name);
        System.out.println("JWT created successfully");
        setCookie(response, jwt);
        System.out.println("Cookie set successfully");

        return user;
    }

    private JWTClaimsSet verifyGoogleToken(String idToken) throws Exception {

        ResourceRetriever rr = new DefaultResourceRetriever(2000, 2000);
        JWKSource<SecurityContext> keySource = new RemoteJWKSet<>(new URL("https://www.googleapis.com/oauth2/v3/certs"), rr);
        ConfigurableJWTProcessor<SecurityContext> jwtProcessor = new DefaultJWTProcessor<>();
        jwtProcessor.setJWSKeySelector(new JWSVerificationKeySelector<>(JWSAlgorithm.RS256, keySource));
        return jwtProcessor.process(idToken, null);
    }

    private String createJwt(Long userId, String email, String name) {
        Instant now = Instant.now();
        SecretKeySpec key = new SecretKeySpec(jwtSecret.getBytes(StandardCharsets.UTF_8), SignatureAlgorithm.HS256.getJcaName());
        return Jwts.builder()
                .setSubject(String.valueOf(userId))
                .claim("email", email)
                .claim("name", name)
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(now.plusSeconds(jwtExpSeconds)))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    private void setCookie(HttpServletResponse res, String jwt) {
        Cookie cookie = new Cookie(cookieName, jwt);
        cookie.setHttpOnly(true);
        cookie.setSecure(cookieSecure);
        cookie.setPath("/");
        cookie.setMaxAge((int) jwtExpSeconds);
        cookie.setAttribute("SameSite", "Lax");
        res.addCookie(cookie);
    }

    public void logout(HttpServletResponse res) {
        Cookie cookie = new Cookie(cookieName, "");
        cookie.setHttpOnly(true);
        cookie.setSecure(cookieSecure);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        cookie.setAttribute("SameSite", "Lax");
        res.addCookie(cookie);
    }

    public User getUserFromToken(String token) throws Exception {
        try {
            SecretKeySpec key = new SecretKeySpec(jwtSecret.getBytes(StandardCharsets.UTF_8), SignatureAlgorithm.HS256.getJcaName());
            var claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            
            Long userId = Long.parseLong(claims.getSubject());
            return userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException("User not found"));
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid token");
        }
    }
}
