package com.scaler.productcatalogserviceevening.config;

import com.scaler.productcatalogserviceevening.clients.AuthClient;
import com.scaler.productcatalogserviceevening.dtos.AuthUserDto;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class TokenCheckFilter extends OncePerRequestFilter {
    // authUrl, restTemplate
    private final RestTemplate restTemplate;
    private final String authServiceBaseUrl;
    private final AuthClient authClient;

    public  TokenCheckFilter(@Value("${auth.service.url}") String authServiceBaseUrl, RestTemplateBuilder restTemplateBuilder, AuthClient authClient) {
        this.authServiceBaseUrl = authServiceBaseUrl;
        this.restTemplate = restTemplateBuilder.build();
        this.authClient = authClient;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        if(request.getMethod().equals("GET")) {
            filterChain.doFilter(request, response);
            return;
        }
        if(request.getRequestURI().contains("import")) {
            filterChain.doFilter(request, response);
            return;
        }
        String authHeader = request.getHeader("Authorization");
        if(authHeader == null) {
            System.out.println("Authorization header not present");
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            return;
        }
        if(!authHeader.startsWith("Bearer ")) {
            System.out.println("Authorization header not formatted correctly");
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            return;
        }
//        ResponseEntity<AuthUserDto> authUserDto;
        AuthUserDto authUserDto = null;
        try{
            String token = authHeader.substring("Bearer ".length());
//            HttpHeaders headers = new HttpHeaders();
//            headers.setBearerAuth(token);

//            authUserDto =
//                    restTemplate.exchange(authServiceBaseUrl + "/auth/validate", HttpMethod.GET, new HttpEntity<>(headers), AuthUserDto.class);
            authUserDto = this.authClient.getAuthUserDto(token);

        }catch(HttpClientErrorException.Unauthorized e){
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            return;
        }
        catch (RestClientException e){
            response.setStatus(HttpStatus.SERVICE_UNAVAILABLE.value());
            return;
        }
        String email = authUserDto.getEmail();
        String role = authUserDto.getRole();
        if(request.getMethod().equals("DELETE") && !role.equals("ADMIN")) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            return;
        }
        filterChain.doFilter(request, response);

    }
}
