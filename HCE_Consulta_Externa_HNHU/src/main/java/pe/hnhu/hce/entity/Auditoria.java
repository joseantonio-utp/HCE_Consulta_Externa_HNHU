package pe.hnhu.hce.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "auditoria")
public class Auditoria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fecha_hora", nullable = false)
    private Instant fechaHora;

    @Column(length = 40, nullable = false)
    private String usuario;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private Perfil rol;

    @Enumerated(EnumType.STRING)
    @Column(length = 36, nullable = false)
    private Accion accion;

    @Column(name = "historia_id")
    private Long historiaId;

    @Column(name = "recurso_id")
    private Long recursoId;

    @Enumerated(EnumType.STRING)
    @Column(length = 24, nullable = false)
    private Resultado resultado;

    @Column(length = 45, nullable = false)
    private String ip;

    @Column(name = "codigo_verificacion", length = 24, columnDefinition = "CHAR(24)")
    private String codigoVerificacion;

    @Column(name = "huella_pdf", length = 64, columnDefinition = "CHAR(64)")
    private String huellaPdf;

    protected Auditoria() {}

    public Auditoria(Instant fechaHora, String usuario, Perfil rol, Accion accion, Long historiaId, Long recursoId, Resultado resultado, String ip, String codigoVerificacion, String huellaPdf) {
        this.fechaHora = fechaHora;
        this.usuario = usuario;
        this.rol = rol;
        this.accion = accion;
        this.historiaId = historiaId;
        this.recursoId = recursoId;
        this.resultado = resultado;
        this.ip = ip;
        this.codigoVerificacion = codigoVerificacion;
        this.huellaPdf = huellaPdf;
    }

    public Long getId() { return id; }
    public Instant getFechaHora() { return fechaHora; }
    public String getUsuario() { return usuario; }
    public Perfil getRol() { return rol; }
    public Accion getAccion() { return accion; }
    public Long getHistoriaId() { return historiaId; }
    public Long getRecursoId() { return recursoId; }
    public Resultado getResultado() { return resultado; }
    public String getIp() { return ip; }
    public String getCodigoVerificacion() { return codigoVerificacion; }
    public String getHuellaPdf() { return huellaPdf; }
}
