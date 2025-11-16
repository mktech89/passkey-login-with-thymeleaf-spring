package com.mk.passkey.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import com.mk.passkey.service.WebAuthnService;

@Controller
public class AuthController {
    
    @Autowired
    private WebAuthnService webAuthnService;
    
    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }
    
    @GetMapping("/login-with-passkey")
    public String loginPage() {
        return "login";
    }
    
    @PostMapping("/api/register/options")
    @ResponseBody
    public Map<String, Object> getRegistrationOptions(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        return webAuthnService.generateRegistrationOptions(username);
    }
    
    @PostMapping("/api/register/verify")
    @ResponseBody
    public Map<String, Object> verifyRegistration(@RequestBody Map<String, Object> request) {
        String username = (String) request.get("username");
        Map<String, Object> credential = (Map<String, Object>) request.get("credential");
        
        webAuthnService.verifyAndSaveCredential(username, credential);
        
        return Map.of("success", true);
    }
    
    @PostMapping("/api/login/options")
    @ResponseBody
    public Map<String, Object> getAuthenticationOptions(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        return webAuthnService.generateAuthenticationOptions(username);
    }
    
    @PostMapping("/api/login/verify")
    @ResponseBody
    public Map<String, Object> verifyAuthentication(@RequestBody Map<String, Object> request) {
        boolean success = webAuthnService.verifyAuthentication(request);
        
        if (success) {
            // Create session, set authentication
            return Map.of("success", true);
        }
        
        return Map.of("success", false);
    }
}
