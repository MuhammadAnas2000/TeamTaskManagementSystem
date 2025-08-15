package com.example.security_service.controller;

import com.example.security_service.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.client.RestTemplate;

import javax.servlet.http.HttpServletRequest;

@RestController
public class ApiGateWayController {

    @Value("${userservice.url}")
    private String userServiceUrl;

    @Value("${teamservice.url}")
    private String teamServiceUrl;
    @Value("${taskservice.url}")
    private String taskServiceUrl;
    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private JwtUtil jwtUtil;

    @RequestMapping("/users/**")
    public ResponseEntity<?> forwardToUserService(HttpServletRequest request,
                                                  @RequestHeader(value = "Authorization", required = false) String authHeader,
                                                  @RequestBody(required = false) String body) {
        return forwardRequest(userServiceUrl, request, authHeader, body);
    }

    @RequestMapping("/teams/**")
    public ResponseEntity<?> forwardToTeamService(HttpServletRequest request,
                                                  @RequestHeader(value = "Authorization", required = false) String authHeader,
                                                  @RequestBody(required = false) String body) {
        return forwardRequest(teamServiceUrl, request, authHeader, body);
    }

    @RequestMapping("/tasks/**")
    public ResponseEntity<?> forwardToTaskService(HttpServletRequest request,
                                                  @RequestHeader(value = "Authorization", required = false) String authHeader,
                                                  @RequestBody(required = false) String body) {
        return forwardRequest(taskServiceUrl, request, authHeader, body);
    }
    private ResponseEntity<?> forwardRequest(String serviceUrl,
                                             HttpServletRequest request,
                                             String authHeader,
                                             String body) {
        if (!jwtUtil.validateToken(authHeader)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or expired token");
        }
        String role = jwtUtil.extractRole(authHeader);
        int userId = jwtUtil.extractUserId(authHeader);
        String path = request.getRequestURI();
        String queryString = request.getQueryString();
        String url = serviceUrl + path + (queryString != null ? "?" + queryString : "");

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", authHeader);
        headers.set("X-Internal-Call", "security-service");
        headers.set("User-Role", role);
        headers.set("User-Id",String.valueOf(userId));
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> entity = new HttpEntity<>(body, headers);
        return restTemplate.exchange(url, HttpMethod.valueOf(request.getMethod()), entity, String.class);
    }
}
