package com.universite.stages.security;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAdvice {

    @ModelAttribute("emailConnecte")
    public String emailConnecte(Authentication authentication) {
        if (authentication == null) {
            return null;
        }
        return authentication.getName();
    }

    @ModelAttribute("roleConnecte")
    public String roleConnecte(Authentication authentication) {
        if (authentication == null) {
            return "";
        }

        return authentication.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .filter(role -> role.startsWith("ROLE_"))
                .map(role -> role.substring(5))
                .findFirst()
                .orElse("");
    }
}
