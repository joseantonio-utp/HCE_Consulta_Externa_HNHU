package pe.hnhu.hce.service;

import org.springframework.http.HttpStatus;
import pe.hnhu.hce.entity.Resultado;

public final class Problema extends RuntimeException {
    private final HttpStatus estado;
    private final Resultado resultado;

    private Problema(HttpStatus estado, Resultado resultado, String mensaje) {
        super(mensaje);
        this.estado = estado;
        this.resultado = resultado;
    }

    public HttpStatus estado() { return estado; }
    public Resultado resultado() { return resultado; }

    public static Problema denegado() {
        return new Problema(HttpStatus.FORBIDDEN, Resultado.DENEGADO, "Tu perfil no tiene acceso a este recurso.");
    }

    public static Problema ausente(String mensaje) {
        return new Problema(HttpStatus.NOT_FOUND, Resultado.NO_ENCONTRADO, mensaje);
    }

    public static Problema pendiente() {
        return new Problema(HttpStatus.CONFLICT, Resultado.NO_DISPONIBLE, "El documento está pendiente de indexación.");
    }

    public static Problema invalido(String mensaje) {
        return new Problema(HttpStatus.BAD_REQUEST, Resultado.ERROR, mensaje);
    }

    public static Problema conflicto(String mensaje) {
        return new Problema(HttpStatus.CONFLICT, Resultado.ERROR, mensaje);
    }
}
