package pe.hnhu.hce.dto;

import java.time.Instant;
import pe.hnhu.hce.entity.*;

public record Registro(Long id, Instant fechaHora, String usuario, Perfil rol, Accion accion, Long historiaId,
                       Long recursoId, Resultado resultado, String ip, String codigoVerificacion, String huellaPdf) {
    public static Registro desde(Auditoria a) {
        return new Registro(a.getId(), a.getFechaHora(), a.getUsuario(), a.getRol(), a.getAccion(),
                a.getHistoriaId(), a.getRecursoId(), a.getResultado(), a.getIp(),
                a.getCodigoVerificacion(), a.getHuellaPdf());
    }
}
