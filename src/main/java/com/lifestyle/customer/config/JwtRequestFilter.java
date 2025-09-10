package com.lifestyle.customer.config;

import com.lifestyle.customer.Data.TokenValidationResp;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

//
//@Component
//@Slf4j
//public class JwtRequestFilter extends OncePerRequestFilter {
//
//    @Autowired
//    private RestTemplate restTemplate;
//
//    //@Value("${auth.service.url:http://localhost:8080}")
//    private String authServiceUrl = "http://localhost:8090"; // ✅ make sure it's not null
//
//    @Override
//    protected boolean shouldNotFilter(HttpServletRequest request) {
//        String path = request.getRequestURI();
//
//        // ✅ Skip JWT validation for public endpoints
//        return path.equals("/api/v1/vendor/register");
//    }
//
//    @Override
//    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
//                                    FilterChain chain) throws ServletException, IOException {
//
//        final String requestTokenHeader = request.getHeader("Authorization");
//
//        if (requestTokenHeader != null && requestTokenHeader.startsWith("Bearer ")) {
//            String jwtToken = requestTokenHeader.substring(7);
//
//            try {
//                TokenValidationResponse validationResponse = validateTokenWithAuthService(jwtToken);
//
//                if (validationResponse.isValid()) {
//                    Collection<SimpleGrantedAuthority> authorities =
//                            validationResponse.getRoles().stream()
//                                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
//                                    .collect(Collectors.toList());
//
//                    UsernamePasswordAuthenticationToken authToken =
//                            new UsernamePasswordAuthenticationToken(
//                                    validationResponse.getUsername(),
//                                    null,
//                                    authorities
//                            );
//
//                    SecurityContextHolder.getContext().setAuthentication(authToken);
//                }
//            } catch (Exception e) {
//                logger.error("Unable to validate JWT Token", e);
//                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//                return;
//            }
//        }
//
//        chain.doFilter(request, response);
//    }
//
//    private TokenValidationResponse validateTokenWithAuthService(String token) {
//        try {
//            HttpHeaders headers = new HttpHeaders();
//            headers.set("Authorization", "Bearer " + token);
//            HttpEntity<String> entity = new HttpEntity<>(headers);
//
//            ResponseEntity<TokenValidationResponse> response = restTemplate.exchange(
//                    authServiceUrl + "api/v1/auth/validate",
//                    HttpMethod.GET,
//                    entity,
//                    TokenValidationResponse.class
//            );
//
//            return response.getBody();
//        } catch (Exception e) {
//            logger.error("Error validating token with auth service", e);
//            return new TokenValidationResponse(false, null, null);
//        }
//    }
//}
//



@Component
public class JwtRequestFilter extends OncePerRequestFilter {

    private final JwtTokenUtil jwtUtil;

    public JwtRequestFilter(JwtTokenUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        final String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);

            try {
                String username = jwtUtil.getUsernameFromToken(token);

                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    // Validate expiration
                    if (!jwtUtil.isTokenExpired(token)) {
                        Claims claims = Jwts.parserBuilder()
                                .setSigningKey(jwtUtil.getSecretKey())
                                .build()
                                .parseClaimsJws(token)
                                .getBody();

                        // ✅ Extract roles (make sure you add roles when generating token)
                        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
                        Object roles = claims.get("roles");
                        if (roles instanceof List<?>) {
                            authorities = ((List<?>) roles).stream()
                                    .map(r -> new SimpleGrantedAuthority("ROLE_" + r.toString()))
                                    .collect(Collectors.toList());
                        }

                        UsernamePasswordAuthenticationToken authToken =
                                new UsernamePasswordAuthenticationToken(username, null, authorities);

                        SecurityContextHolder.getContext().setAuthentication(authToken);
                    }
                }
            } catch (Exception e) {
                logger.error("Invalid JWT Token", e);
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }
        }

        chain.doFilter(request, response);
    }
}
