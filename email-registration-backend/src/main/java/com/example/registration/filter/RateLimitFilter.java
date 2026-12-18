package com.example.registration.filter;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import com.example.registration.dto.ApiResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.ObjectMapper;
@Component
public class RateLimitFilter extends OncePerRequestFilter {
    private final ObjectMapper objectMapper;
    private final Map<String, RateLimitEntry> requestCounters=new ConcurrentHashMap<>();
    public RateLimitFilter(ObjectMapper objectMapper) {
        this.objectMapper=objectMapper;
    }
    @Override
    protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain filterChain) throws ServletException, IOException {
        if(!"POST".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }
        String path=request.getRequestURI();
        RateLimitPolicy policy=getPolicy(path);
        if(policy==null) {
            filterChain.doFilter(request, response);
            return;
        }
        String clientIp=request.getRemoteAddr();
        String key=path+":"+clientIp;
        RateLimitEntry entry=requestCounters.computeIfAbsent(key, ignored -> new RateLimitEntry());
        long retryAfter=entry.tryAcquire(policy.maxRequests,policy.windowMillis);
        if(retryAfter>0) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.setHeader("Retry-After",String.valueOf(retryAfter));
            ApiResponse apiResponse=new ApiResponse(false,"Too many requests. Please try again later.",null);
            objectMapper.writeValue(response.getOutputStream(),apiResponse);
            return;
        }
        filterChain.doFilter(request, response);
    }
    private RateLimitPolicy getPolicy(String path) {
        return switch(path) {
            case "/api/auth/login"->new RateLimitPolicy(5,60_000);
            case "/api/users/register"->new RateLimitPolicy(5,600_000);
            case "/api/users/forgot-password"->new RateLimitPolicy(5,900_000);
            case "/api/users/reset-password"->new RateLimitPolicy(5,60_000);
            default->null;
        };
    }
    @Scheduled(fixedDelay=300_000)
    public void cleanExpiredEntries() {
        requestCounters.entrySet().removeIf(entry->entry.getValue().isExpired());
    }
    private static class RateLimitEntry {
        private long windowStart=System.currentTimeMillis();
        private int requestCount=0;
        synchronized long tryAcquire(int maxRequests,long windowMillis) {
            long now=System.currentTimeMillis();
            if (now-windowStart>=windowMillis) {
                windowStart=now;
                requestCount=0;
            }
            if (requestCount>=maxRequests) {
                return Math.max(1,(windowMillis-(now-windowStart)+999)/1000);
            }
            requestCount++;
            return 0;
        }
        synchronized boolean isExpired() {
            return System.currentTimeMillis()-windowStart>900_000;
        }
    }
    private static class RateLimitPolicy {
        private final int maxRequests;
        private final long windowMillis;
        private RateLimitPolicy(int maxRequests,long windowMillis) {
            this.maxRequests=maxRequests;
            this.windowMillis=windowMillis;
        }
    }
}