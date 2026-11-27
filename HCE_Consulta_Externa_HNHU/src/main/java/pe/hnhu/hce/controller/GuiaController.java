package pe.hnhu.hce.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import pe.hnhu.hce.dto.Guias;
import pe.hnhu.hce.dto.Pagina;
import pe.hnhu.hce.entity.CategoriaGuia;
import pe.hnhu.hce.security.Actor;
import pe.hnhu.hce.service.GuiaService;

@RestController
@RequestMapping("/api/guias")
public class GuiaController {
    private final GuiaService guias;

    public GuiaController(GuiaService guias) {
        this.guias = guias;
    }

    @GetMapping
    public Pagina<Guias.Fila> listar(@RequestParam(required = false) CategoriaGuia categoria,
                                     @RequestParam(defaultValue = "") @Size(max = 140) String q,
                                     @RequestParam(defaultValue = "0") @Min(0) @Max(100000) int page,
                                     @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size) {
        return guias.buscar(categoria, q, page, size);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Guias.Fila> subir(@Valid @ModelAttribute Guias.Alta alta, Authentication auth,
                                           HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(guias.subir(alta, Actor.desde(auth, request)));
    }

    @GetMapping("/{id}/descargar")
    public ResponseEntity<byte[]> descargar(@PathVariable @Positive long id, Authentication auth,
                                             HttpServletRequest request) {
        return PdfRespuesta.adjunto("guia-" + id + ".pdf", guias.descargar(id, Actor.desde(auth, request)));
    }
}
