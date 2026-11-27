package pe.hnhu.hce.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;

@Service
public class AuthSession {
    private final AuthenticationManager authentication;
    private final SecurityContextRepository sessions;

    public AuthSession(AuthenticationManager authentication, SecurityContextRepository sessions) {
        this.authentication = authentication;
        this.sessions = sessions;
    }

    public Identidad login(String usuario, String clave, HttpServletRequest request, HttpServletResponse response) {
        if (clave.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new org.springframework.security.authentication.BadCredentialsException("Credenciales inválidas.");
        }
        Authentication result = authentication.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(usuario, clave));
        HttpSession old = request.getSession(false);
        if (old != null) {
            old.invalidate();
        }
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(result);
        SecurityContextHolder.setContext(context);
        sessions.saveContext(context, request, response);
        return (Identidad) result.getPrincipal();
    }
}
