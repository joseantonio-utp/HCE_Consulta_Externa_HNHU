package pe.hnhu.hce.dto;

import java.time.LocalDate;
import pe.hnhu.hce.entity.EstadoDocumento;
import pe.hnhu.hce.entity.EstadoHistoria;

public final class Historias {
    private Historias() {}

    public record Fila(Long id, String numero, String dni, String nombres, String apellidos,
                       String servicio, EstadoHistoria estado) {}

    public record Detalle(Long id, String numero, String dni, String nombres, String apellidos,
                          LocalDate nacimiento, String servicio, EstadoHistoria estado) {}

    public record Documento(Long id, String titulo, LocalDate fecha, EstadoDocumento estado) {}

    public record Contenido(Long id, String titulo, LocalDate fecha, EstadoDocumento estado, String contenido) {}

    public record Resumen(long digitalizadas, long parciales, long pendientes) {}
}
