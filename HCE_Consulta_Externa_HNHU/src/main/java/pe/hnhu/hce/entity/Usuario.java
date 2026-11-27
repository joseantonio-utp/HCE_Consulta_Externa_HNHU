package pe.hnhu.hce.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "usuario")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre_usuario", length = 40, nullable = false)
    private String nombreUsuario;

    @Column(name = "nombre_visible", length = 100, nullable = false)
    private String nombreVisible;

    @Column(name = "clave_hash", length = 100, nullable = false)
    private String claveHash;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rol_codigo")
    private Rol rol;

    private boolean habilitado;

    protected Usuario() {}

    public Long getId() { return id; }
    public String getNombreUsuario() { return nombreUsuario; }
    public String getNombreVisible() { return nombreVisible; }
    public String getClaveHash() { return claveHash; }
    public Rol getRol() { return rol; }
    public boolean isHabilitado() { return habilitado; }
}
