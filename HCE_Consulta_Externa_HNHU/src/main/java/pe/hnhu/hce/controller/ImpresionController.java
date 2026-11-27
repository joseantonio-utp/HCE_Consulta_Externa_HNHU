package pe.hnhu.hce.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import pe.hnhu.hce.security.Actor;
import pe.hnhu.hce.service.ImpresionService;

@RestController
@RequestMapping("/api/historias")
public class ImpresionController {
    private final ImpresionService impresion;

    public ImpresionController(ImpresionService impresion) {
        this.impresion = impresion;
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> pdf(@PathVariable @Positive long id, Authentication auth, HttpServletRequest request) {
        return PdfRespuesta.adjunto("historia-" + id + ".pdf", impresion.emitir(id, Actor.desde(auth, request)));
    }
}
