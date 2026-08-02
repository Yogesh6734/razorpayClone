package com.yogesh.razorpay.common.idempotency;

import com.yogesh.razorpay.common.exception.IdempotencyConflictException;
import com.yogesh.razorpay.merchant.security.MerchantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class IdempotencyFilter extends OncePerRequestFilter {

    private static final Set<String> GUARDED_METHODS = Set.of("POST", "PUT", "PATCH");
    private final MerchantContext merchantContext;
    private final IdempotencyStore idempotencyStore;
    private static final Duration IN_PROGRESS_TTL = Duration.ofSeconds(30);
    private static final Duration COMPLETED_TTL = Duration.ofHours(24);
    private final HandlerExceptionResolver handlerExceptionResolver;
    private static final String SEPARATOR = "|";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        if(!GUARDED_METHODS.contains(request.getMethod())){
            chain.doFilter(request, response);
            return;
        }

        String rawKey = request.getHeader("X-Idempotency-Key");

        if( rawKey == null || rawKey.isBlank()){
            chain.doFilter(request, response);
            return;
        }

        UUID merchantId = merchantContext.getMerchantId();
        String key = merchantId !=null ? merchantId + ":" + rawKey : rawKey;

        //make idempotency key thread safe if multiple requests with same idempotency key are
        //made concurrently we should not create multiple entries in the database for the same key
        //we should provide same response.
        boolean claimed = idempotencyStore.setIfAbsent(key, IN_PROGRESS_TTL);

        if(!claimed){//another thread is already processing this idempotency key

            Optional<String> existing = idempotencyStore.get(key);

            //it's possible that idempotency key is not set in redis as request is not reached to controller
            if(existing.isPresent() && !IdempotencyStore.IN_PROGRESS.equals(existing.get())){
                //it's not in progress, but coming from the actual value stored in redis.
                //means data is stored in db return same response.

                replay(request, response, existing.get());
            }else{
                //it's in progress by another thread and merchant make multiple request within
                //short span of time.

                var ex = new IdempotencyConflictException("Request with same idempotency " +
                        "key is already in progress.");

                //pass null so global exception will handle this
                handlerExceptionResolver.resolveException(request, response, null, ex);
            }
            return;
        }

        //first time claim

        ContentCachingResponseWrapper wrapper = new ContentCachingResponseWrapper(response);
        //with help of this we can log, cache , etc the response

        try{
            chain.doFilter(request,wrapper);
        }finally {
            int status = wrapper.getStatus();
            byte[] bodyBytes = wrapper.getContentAsByteArray();
            String body = new String(bodyBytes, StandardCharsets.UTF_8);

            if(status < 400 && bodyBytes.length>0){
                String stored = status + SEPARATOR + body;
                idempotencyStore.store(key, stored, COMPLETED_TTL);
                log.debug("Idempotency filter stored response status={} key={}", status, key);
            }else{
                idempotencyStore.delete(key);
                log.debug("Idempotency filter deleted key={} due to error response status={}", key, status);
            }

            wrapper.copyBodyToResponse();
        }


    }

    private void replay(HttpServletRequest request, HttpServletResponse response, String stored) throws IOException {
        int separatorIndex = stored.indexOf(SEPARATOR);
        if(separatorIndex < 0){
            var ex = new IdempotencyConflictException("Separator index is invalid.");
            handlerExceptionResolver.resolveException(request, response, null, ex);
        }
        int status = Integer.parseInt(stored.substring(0, separatorIndex));
        String body = stored.substring(separatorIndex + 1);

        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getOutputStream().write(body.getBytes(StandardCharsets.UTF_8));

        // if we want to update response we can do directly with normal HttpServletResponse methods.
        // but if we want hold of the whole response object to before send to controller layer
        // then we have to use ContentCachingResponseWrapper.
    }
}
