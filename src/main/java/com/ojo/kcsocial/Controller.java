package com.ojo.kcsocial;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class Controller {

    @GetMapping("/public/hello")
    public String hello() {
        return "Hello! This is a public endpoint.";
    }

    // Protected endpoint - any authenticated user
    @GetMapping("/user/profile")
    public String getUserProfile(@AuthenticationPrincipal Jwt jwt) {
        // Extract info from JWT
        String email = jwt.getClaimAsString("email");
        String name = jwt.getClaimAsString("name");

        return "Hello " + name + " (" + email + ")";
    }

    // Role-protected endpoint - only admin
    @GetMapping("/admin/dashboard")
    public String getAdminDashboard(@AuthenticationPrincipal Jwt jwt) {
        return "Admin dashboard - user roles: " + jwt.getClaimAsStringList("roles");
    }

}