package pe.hnhu.hce.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Locale;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import pe.hnhu.hce.security.AuthSession;
import pe.hnhu.hce.security.Identidad;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthSession auth;

    public AuthController(AuthSession auth) {
        this.auth = auth;
    }

    public record Credenciales(@NotBlank @Pattern(regexp = "[A-Za-z0-9_.-]{1,40}") String usuario,
                               @NotBlank @Size(max = 72) String clave) {}

    public record Token(String encabezado, String token) {}

    @GetMapping("/csrf")
    public Token csrf(CsrfToken csrf) {
        return new Token(csrf.getHeaderName(), csrf.getToken());
    }

    @PostMapping("/login")
    public Identidad login(@Valid @RequestBody Credenciales body,
                           HttpServletRequest request, HttpServletResponse response) {
        return auth.login(body.usuario().toLowerCase(Locale.ROOT), body.clave(), request, response);
    }

    @GetMapping("/sesion")
    public Identidad sesion(@AuthenticationPrincipal Identidad identidad) {
        return identidad;
    }
}
