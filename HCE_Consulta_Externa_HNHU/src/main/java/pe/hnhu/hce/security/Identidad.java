package pe.hnhu.hce.security;

import java.io.Serializable;
import pe.hnhu.hce.entity.Perfil;

public record Identidad(String usuario, String nombre, Perfil rol) implements Serializable {}
