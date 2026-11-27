package pe.hnhu.hce.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "historia_clinica")
public class HistoriaClinica {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 24, nullable = false)
    private String numero;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "paciente_id", unique = true)
    private Paciente paciente;

    @Column(length = 100, nullable = false)
    private String servicio;

    @Enumerated(EnumType.STRING)
    @Column(length = 28, nullable = false)
    private EstadoHistoria estado;

    protected HistoriaClinica() {}

    public Long getId() { return id; }
    public String getNumero() { return numero; }
    public Paciente getPaciente() { return paciente; }
    public String getServicio() { return servicio; }
    public EstadoHistoria getEstado() { return estado; }
}
