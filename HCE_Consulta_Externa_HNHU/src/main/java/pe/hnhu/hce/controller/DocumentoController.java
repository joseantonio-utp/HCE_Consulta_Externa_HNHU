package pe.hnhu.hce.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Positive;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import pe.hnhu.hce.dto.Historias;
import pe.hnhu.hce.security.Actor;
import pe.hnhu.hce.service.HistoriaService;

@RestController
@RequestMapping("/api/documentos")
public class DocumentoController {
    private final HistoriaService historias;

    public DocumentoController(HistoriaService historias) {
        this.historias = historias;
    }

    @GetMapping("/{id}")
    public Historias.Contenido contenido(@PathVariable @Positive long id, Authentication auth,
                                         HttpServletRequest request) {
        return historias.contenido(id, Actor.desde(auth, request));
    }
}
