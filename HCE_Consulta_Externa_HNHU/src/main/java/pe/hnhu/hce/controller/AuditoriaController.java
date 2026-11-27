package pe.hnhu.hce.controller;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import pe.hnhu.hce.dto.Pagina;
import pe.hnhu.hce.dto.Registro;
import pe.hnhu.hce.entity.Accion;
import pe.hnhu.hce.service.AuditoriaService;

@RestController
@RequestMapping("/api/auditoria")
public class AuditoriaController {
    private final AuditoriaService auditoria;

    public AuditoriaController(AuditoriaService auditoria) {
        this.auditoria = auditoria;
    }

    @GetMapping
    public Pagina<Registro> buscar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) @Size(max = 40) String usuario,
            @RequestParam(required = false) Accion accion,
            @RequestParam(required = false) @Pattern(regexp = "(?i)(?:[0-9a-f]{24})?") String codigo,
            @RequestParam(defaultValue = "0") @Min(0) @Max(100000) int page,
            @RequestParam(defaultValue = "15") @Min(1) @Max(50) int size) {
        return auditoria.buscar(desde, hasta, usuario, accion, codigo, page, size);
    }
}
