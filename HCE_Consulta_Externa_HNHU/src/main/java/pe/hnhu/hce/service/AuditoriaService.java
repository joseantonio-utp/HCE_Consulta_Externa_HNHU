package pe.hnhu.hce.service;

import jakarta.persistence.criteria.Predicate;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Locale;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.hnhu.hce.dto.Pagina;
import pe.hnhu.hce.dto.Registro;
import pe.hnhu.hce.entity.*;
import pe.hnhu.hce.repository.AuditoriaRepository;
import pe.hnhu.hce.security.Actor;

@Service
public class AuditoriaService {
    public static final ZoneId LIMA = ZoneId.of("America/Lima");
    private final AuditoriaRepository registros;

    public AuditoriaService(AuditoriaRepository registros) {
        this.registros = registros;
    }

    @Transactional
    public void registrar(Actor actor, Accion accion, Long historia, Long recurso, Resultado resultado) {
        guardar(actor, accion, historia, recurso, resultado, null, null, Instant.now());
    }

    @Transactional
    public void registrarImpresion(Actor actor, long historia, String codigo, String huella, Instant emision) {
        guardar(actor, Accion.IMPRIMIR_HISTORIA, historia, null, Resultado.EXITOSO, codigo, huella, emision);
    }

    private void guardar(Actor actor, Accion accion, Long historia, Long recurso, Resultado resultado,
                         String codigo, String huella, Instant fecha) {
        registros.save(new Auditoria(fecha, actor.identidad().usuario(), actor.identidad().rol(),
                accion, historia, recurso, resultado, actor.ip(), codigo, huella));
    }

    @Transactional(readOnly = true)
    public Pagina<Registro> buscar(LocalDate desde, LocalDate hasta, String usuario, Accion accion,
                                   String codigo, int pagina, int tamano) {
        if (desde != null && hasta != null && hasta.isBefore(desde)) {
            throw Problema.invalido("La fecha hasta debe ser igual o posterior a la fecha desde.");
        }
        Specification<Auditoria> filtros = (registro, consulta, cb) -> {
            var condiciones = new ArrayList<Predicate>();
            if (desde != null) {
                condiciones.add(cb.greaterThanOrEqualTo(registro.get("fechaHora"), desde.atStartOfDay(LIMA).toInstant()));
            }
            if (hasta != null) {
                condiciones.add(cb.lessThan(registro.get("fechaHora"), hasta.plusDays(1).atStartOfDay(LIMA).toInstant()));
            }
            if (usuario != null && !usuario.isBlank()) {
                condiciones.add(cb.equal(registro.get("usuario"), usuario.strip().toLowerCase(Locale.ROOT)));
            }
            if (accion != null) {
                condiciones.add(cb.equal(registro.get("accion"), accion));
            }
            if (codigo != null && !codigo.isBlank()) {
                condiciones.add(cb.equal(registro.get("codigoVerificacion"), codigo.strip().toUpperCase(Locale.ROOT)));
            }
            return cb.and(condiciones.toArray(Predicate[]::new));
        };
        var orden = Sort.by(Sort.Direction.DESC, "fechaHora", "id");
        return Pagina.desde(registros.findAll(filtros, PageRequest.of(pagina, tamano, orden)).map(Registro::desde));
    }
}
