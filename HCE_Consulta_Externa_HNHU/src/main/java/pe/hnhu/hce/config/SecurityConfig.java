package pe.hnhu.hce.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import pe.hnhu.hce.dto.ErrorApi;
import pe.hnhu.hce.entity.Accion;
import pe.hnhu.hce.entity.Resultado;
import pe.hnhu.hce.security.Actor;
import pe.hnhu.hce.service.AuditoriaService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.csrf.CsrfException;
import pe.hnhu.hce.repository.UsuarioRepository;
import pe.hnhu.hce.security.Identidad;

@Configuration
public class SecurityConfig {
    @Bean
    AuthenticationManager authenticationManager(UsuarioRepository usuarios) {
        var provider = new DaoAuthenticationProvider(nombre -> usuarios.findByNombreUsuario(nombre)
                .map(usuario -> new UsuarioAutenticable(
                        new Identidad(usuario.getNombreUsuario(), usuario.getNombreVisible(), usuario.getRol().getCodigo()),
                        usuario.getClaveHash(), usuario.isHabilitado()))
                .orElseThrow(() -> new UsernameNotFoundException("Credenciales inválidas.")));

        provider.setPasswordEncoder(new BCryptPasswordEncoder());
        provider.setForcePrincipalAsString(false);
        var dao = new ProviderManager(provider);
        return input -> {
            var verified = dao.authenticate(input);
            var user = (UsuarioAutenticable) verified.getPrincipal();
            return org.springframework.security.authentication.UsernamePasswordAuthenticationToken.authenticated(
                    user.identidad, null, verified.getAuthorities());
        };
    }

    @Bean
    SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    SecurityFilterChain filtros(HttpSecurity http, SecurityContextRepository sessions, ObjectMapper json,
                               AuditoriaService auditoria) throws Exception {
        return http
                .securityContext(context -> context.securityContextRepository(sessions))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/", "/index.html", "/login.html", "/assets/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/auth/csrf").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/auditoria").hasRole("ADMINISTRATIVO")
                        .requestMatchers(HttpMethod.POST, "/api/guias").hasAnyRole("ARCHIVO", "ADMINISTRATIVO")
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().denyAll())
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint((req, res, e) ->
                                ErrorApi.escribir(res, json, 401, "Inicia sesión para continuar."))
                        .accessDeniedHandler((req, res, e) -> {
                            if (e instanceof CsrfException) {
                                ErrorApi.escribir(res, json, 403, "La validación de seguridad de la solicitud venció. Actualiza la página.");
                                return;
                            }
                            var authentication = SecurityContextHolder.getContext().getAuthentication();
                            if (authentication != null && authentication.getPrincipal() instanceof Identidad) {
                                Accion accion = switch (req.getServletPath()) {
                                    case "/api/guias" -> Accion.SUBIR_GUIA;
                                    case "/api/auditoria" -> Accion.CONSULTAR_AUDITORIA;
                                    default -> null;
                                };
                                if (accion != null) {
                                    auditoria.registrar(Actor.desde(authentication, req), accion, null, null, Resultado.DENEGADO);
                                }
                            }
                            ErrorApi.escribir(res, json, 403, "Tu perfil no tiene acceso a este recurso.");
                        }))
                .requestCache(cache -> cache.disable())
                .logout(logout -> logout.logoutUrl("/api/auth/logout").deleteCookies("HCESESSION")
                        .logoutSuccessHandler((req, res, authentication) -> res.setStatus(204)))
                .headers(headers -> headers.contentSecurityPolicy(csp -> csp.policyDirectives(
                        "default-src 'self'; script-src 'self'; style-src 'self'; img-src 'self'; "
                        + "object-src 'none'; frame-ancestors 'none'; base-uri 'none'; form-action 'self'")))
                .build();
    }

    private static final class UsuarioAutenticable extends User {
        private final Identidad identidad;

        UsuarioAutenticable(Identidad identidad, String hash, boolean habilitado) {
            super(identidad.usuario(), hash, habilitado, true, true, true,
                    List.of(new SimpleGrantedAuthority("ROLE_" + identidad.rol().name())));
            this.identidad = identidad;
        }

        @Override
        public String toString() {
            return identidad.usuario();
        }
    }
}
