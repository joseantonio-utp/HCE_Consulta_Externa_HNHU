package pe.hnhu.hce.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "documento_clinico")
public class DocumentoClinico {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "historia_id")
    private HistoriaClinica historia;

    @Column(length = 140, nullable = false)
    private String titulo;

    private LocalDate fecha;

    @Enumerated(EnumType.STRING)
    @Column(length = 28, nullable = false)
    private EstadoDocumento estado;

    @Column(columnDefinition = "TEXT")
    private String contenido;

    protected DocumentoClinico() {}

    public Long getId() { return id; }
    public HistoriaClinica getHistoria() { return historia; }
    public String getTitulo() { return titulo; }
    public LocalDate getFecha() { return fecha; }
    public EstadoDocumento getEstado() { return estado; }
    public String getContenido() { return contenido; }
}
