package pe.hnhu.hce.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;
import pe.hnhu.hce.entity.CategoriaGuia;

public final class Guias {
    private Guias() {}

    public record Fila(Long id, String titulo, CategoriaGuia categoria, String version, LocalDate fechaVigencia) {}

    public record Alta(@NotBlank @Size(max = 140) String titulo, @NotNull CategoriaGuia categoria,
                       @NotBlank @Size(max = 24) String version,
                       @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaVigencia,
                       @NotNull MultipartFile archivo) {}
}
