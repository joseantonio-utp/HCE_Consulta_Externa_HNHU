package pe.hnhu.hce.security;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;

public record Actor(Identidad identidad, String ip) {
    public static Actor desde(Authentication auth, HttpServletRequest request) {
        return new Actor((Identidad) auth.getPrincipal(), request.getRemoteAddr());
    }
}
