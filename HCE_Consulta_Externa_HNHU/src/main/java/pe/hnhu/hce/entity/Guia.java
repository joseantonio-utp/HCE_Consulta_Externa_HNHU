package pe.hnhu.hce.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "guia")
public class Guia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 140, nullable = false)
    private String titulo;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private CategoriaGuia categoria;

    @Column(length = 24, nullable = false)
    private String version;

    @Column(name = "fecha_vigencia", nullable = false)
    private LocalDate fechaVigencia;

    @Column(name = "archivo_pdf", nullable = false, columnDefinition = "MEDIUMBLOB")
    private byte[] archivoPdf;

    protected Guia() {}

    public Guia(String titulo, CategoriaGuia categoria, String version, LocalDate fechaVigencia, byte[] archivoPdf) {
        this.titulo = titulo;
        this.categoria = categoria;
        this.version = version;
        this.fechaVigencia = fechaVigencia;
        this.archivoPdf = archivoPdf;
    }

    public Long getId() { return id; }
}
