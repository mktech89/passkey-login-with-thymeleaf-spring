package com.mk.passkey.service;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mk.passkey.entity.Credential;
import com.mk.passkey.entity.User;
import com.mk.passkey.repository.CredentialRepository;
import com.mk.passkey.repository.UserRepository;

@Service
public class WebAuthnService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private CredentialRepository credentialRepository;
    
    private final String rpId = "localhost"; // Your domain
    private final String rpName = "My Spring Boot App";
    
    // Generate registration options
    public Map<String, Object> generateRegistrationOptions(String username) {
        User user = userRepository.findByUsername(username)
            .orElseGet(() -> {
                User newUser = new User();
                newUser.setUsername(username);
                newUser.setDisplayName(username);
                return userRepository.save(newUser);
            });
        
        byte[] userId = String.valueOf(user.getId()).getBytes();
        byte[] challenge = generateChallenge();
        
        Map<String, Object> options = new HashMap<>();
        options.put("challenge", Base64.getUrlEncoder().withoutPadding().encodeToString(challenge));
        
        Map<String, Object> rp = new HashMap<>();
        rp.put("name", rpName);
        rp.put("id", rpId);
        options.put("rp", rp);
        
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", Base64.getUrlEncoder().withoutPadding().encodeToString(userId));
        userInfo.put("name", username);
        userInfo.put("displayName", user.getDisplayName());
        options.put("user", userInfo);
        
        List<Map<String, Object>> pubKeyCredParams = new ArrayList<>();
        Map<String, Object> es256 = new HashMap<>();
        es256.put("type", "public-key");
        es256.put("alg", -7); // ES256
        pubKeyCredParams.add(es256);
        
        Map<String, Object> rs256 = new HashMap<>();
        rs256.put("type", "public-key");
        rs256.put("alg", -257); // RS256
        pubKeyCredParams.add(rs256);
        
        options.put("pubKeyCredParams", pubKeyCredParams);
        options.put("timeout", 60000);
        options.put("attestation", "none");
        
        Map<String, Object> authenticatorSelection = new HashMap<>();
        authenticatorSelection.put("authenticatorAttachment", "platform");
        authenticatorSelection.put("requireResidentKey", false);
        authenticatorSelection.put("userVerification", "preferred");
        options.put("authenticatorSelection", authenticatorSelection);
        
        return options;
    }
    
    // Generate authentication options
    public Map<String, Object> generateAuthenticationOptions(String username) {
        byte[] challenge = generateChallenge();
        
        Map<String, Object> options = new HashMap<>();
        options.put("challenge", Base64.getUrlEncoder().withoutPadding().encodeToString(challenge));
        options.put("timeout", 60000);
        options.put("rpId", rpId);
        options.put("userVerification", "preferred");
        
        // Optionally add allowCredentials if you want to limit to specific credentials
        
        return options;
    }
    
    private byte[] generateChallenge() {
        byte[] challenge = new byte[32];
        new SecureRandom().nextBytes(challenge);
        return challenge;
    }
    
    // Verify registration
    public void verifyAndSaveCredential(String username, Map<String, Object> credential) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Extract and save credential
        String credentialId = (String) credential.get("id");
        String publicKeyBase64 = (String) ((Map) credential.get("response")).get("publicKey");
        
        Credential cred = new Credential();
        cred.setUser(user);
        cred.setCredentialId(credentialId);
        cred.setPublicKey(Base64.getUrlDecoder().decode(publicKeyBase64));
        cred.setSignCount(0);
        
        credentialRepository.save(cred);
    }
    
    // Verify authentication
    public boolean verifyAuthentication(Map<String, Object> assertion) {
        String credentialId = (String) assertion.get("id");
        
        Credential credential = credentialRepository.findByCredentialId(credentialId)
            .orElseThrow(() -> new RuntimeException("Credential not found"));
        
        // Here you would verify the signature using webauthn4j
        // This is simplified - in production, use WebAuthn4J's full verification
        
        return true; // Simplified
    }
}
