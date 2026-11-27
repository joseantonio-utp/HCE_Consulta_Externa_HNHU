package pe.hnhu.hce.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import pe.hnhu.hce.dto.Historias;
import pe.hnhu.hce.dto.Pagina;
import pe.hnhu.hce.security.Actor;
import pe.hnhu.hce.service.HistoriaService;

@RestController
@RequestMapping("/api/historias")
public class HistoriaController {
    private final HistoriaService historias;

    public HistoriaController(HistoriaService historias) {
        this.historias = historias;
    }

    @GetMapping
    public Pagina<Historias.Fila> buscar(@RequestParam(defaultValue = "") @Size(max = 100) String q,
                                         @RequestParam(defaultValue = "0") @Min(0) @Max(100000) int page,
                                         @RequestParam(defaultValue = "8") @Min(1) @Max(50) int size,
                                         Authentication auth, HttpServletRequest request) {
        return historias.buscar(q, page, size, Actor.desde(auth, request));
    }

    @GetMapping("/resumen")
    public Historias.Resumen resumen() {
        return historias.resumen();
    }

    @GetMapping("/{id}")
    public Historias.Detalle detalle(@PathVariable @Positive long id, Authentication auth, HttpServletRequest request) {
        return historias.detalle(id, Actor.desde(auth, request));
    }

    @GetMapping("/{id}/documentos")
    public List<Historias.Documento> documentos(@PathVariable @Positive long id, Authentication auth,
                                                HttpServletRequest request) {
        return historias.documentos(id, Actor.desde(auth, request));
    }
}
