package pe.hnhu.hce.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "rol")
public class Rol {
    @Id
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Perfil codigo;

    protected Rol() {}

    public Perfil getCodigo() { return codigo; }
}
