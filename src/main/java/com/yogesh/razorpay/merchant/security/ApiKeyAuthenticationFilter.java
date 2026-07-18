package com.yogesh.razorpay.merchant.security;

import com.yogesh.razorpay.merchant.entity.ApiKey;
import com.yogesh.razorpay.merchant.repository.ApiKeyRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.BadRequestException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password4j.BcryptPassword4jPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {

    private final HandlerExceptionResolver handlerExceptionResolver;
    private static final String BASIC_PREFIX = "Basic ";
    private final ApiKeyRepository apiKeyRepository;
    private final BCryptPasswordEncoder BCRYPT_PASSWORD_ENCODER = new BCryptPasswordEncoder();
    private final MerchantContext merchantContext;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        log.info("Incoming request: {}", request.getRequestURI());

        try{

            String header= request.getHeader("Authorization");

            if(header == null || !header.startsWith(BASIC_PREFIX)){
                filterChain.doFilter(request, response);
            }

            String[] credentials = decode(header);

            if (credentials== null){
                throw new BadRequestException("Malformed API key header");
            }

            String keyId = credentials[0];
            String rawSecret = credentials[1];

            ApiKey apiKey = apiKeyRepository.findByKeyId(keyId)
                    .orElseThrow(() -> new BadRequestException("Invalid or missing API key"));

            if(!apiKey.isEnabled() || !secretMatches(rawSecret, apiKey)){
                throw new BadRequestException("Invalid or missing API key");
            }

            var auth = new UsernamePasswordAuthenticationToken(keyId, null, List.of(
                    new SimpleGrantedAuthority("API_KEY_ROLE")
            ));

            SecurityContextHolder.getContext().setAuthentication(auth);
            merchantContext.setMerchantId(apiKey.getMerchant().getId());
            merchantContext.setKeyId(apiKey.getKeyId());

            filterChain.doFilter(request, response);
        }catch (Exception e){
            handlerExceptionResolver.resolveException(request, response, null, e);
        }
    }

    private boolean secretMatches(String rawSecret, ApiKey apiKey) {
        if (BCRYPT_PASSWORD_ENCODER.matches(rawSecret, apiKey.getKeySecretHash())){
            return true;
        }

        boolean isInGracePeriod = apiKey.getGracePeriodExpiresAt()!= null &&
                LocalDateTime.now().isBefore(apiKey.getGracePeriodExpiresAt());

        return isInGracePeriod &&
                apiKey.getPreviousKeySecretHash()!= null &&
                BCRYPT_PASSWORD_ENCODER.matches(rawSecret,apiKey.getPreviousKeySecretHash());
    }

    private String[] decode(String header) {
        String encoded = header.substring(BASIC_PREFIX.length());
        String decoded = new String(Base64.getDecoder().decode(encoded), StandardCharsets.UTF_8);
        int colonIndex = decoded.indexOf(":");
        if (colonIndex < 1) {
            return null;
        }
        return new String[]{decoded.substring(0,colonIndex), decoded.substring(colonIndex+1)};
    }
}
