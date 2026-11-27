package pe.hnhu.hce.service;

import java.util.EnumMap;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import pe.hnhu.hce.dto.Historias;
import pe.hnhu.hce.dto.Pagina;
import pe.hnhu.hce.entity.*;
import pe.hnhu.hce.repository.DocumentoRepository;
import pe.hnhu.hce.repository.HistoriaRepository;
import pe.hnhu.hce.security.Actor;

@Service
public class HistoriaService {
    private final HistoriaRepository historias;
    private final DocumentoRepository documentos;
    private final AuditoriaService auditoria;

    public HistoriaService(HistoriaRepository historias, DocumentoRepository documentos, AuditoriaService auditoria) {
        this.historias = historias;
        this.documentos = documentos;
        this.auditoria = auditoria;
    }

    public Pagina<Historias.Fila> buscar(String q, int pagina, int tamano, Actor actor) {
        var resultados = historias.buscar(q.strip(), FiltroTexto.contiene(q), PageRequest.of(pagina, tamano));
        auditoria.registrar(actor, Accion.BUSCAR_HISTORIAS, null, null,
                resultados.getTotalElements() == 0 ? Resultado.SIN_RESULTADOS : Resultado.EXITOSO);
        return Pagina.desde(resultados);
    }

    public Historias.Resumen resumen() {
        var totales = new EnumMap<EstadoHistoria, Long>(EstadoHistoria.class);
        historias.contarEstados().forEach(fila -> totales.put(fila.getEstado(), fila.getTotal()));
        return new Historias.Resumen(totales.getOrDefault(EstadoHistoria.DIGITALIZADO, 0L),
                totales.getOrDefault(EstadoHistoria.PARCIAL, 0L),
                totales.getOrDefault(EstadoHistoria.PENDIENTE_INDEXACION, 0L));
    }

    public Historias.Detalle detalle(long id, Actor actor) {
        var detalle = historias.detalle(id);
        auditoria.registrar(actor, Accion.CONSULTAR_HISTORIA, id, null,
                detalle.isPresent() ? Resultado.EXITOSO : Resultado.NO_ENCONTRADO);
        return detalle.orElseThrow(() -> Problema.ausente("No se encontró la historia clínica."));
    }

    public List<Historias.Documento> documentos(long id, Actor actor) {
        if (!historias.existsById(id)) {
            auditoria.registrar(actor, Accion.LISTAR_DOCUMENTOS, id, null, Resultado.NO_ENCONTRADO);
            throw Problema.ausente("No se encontró la historia clínica.");
        }
        var lista = documentos.listar(id);
        auditoria.registrar(actor, Accion.LISTAR_DOCUMENTOS, id, null,
                lista.isEmpty() ? Resultado.SIN_RESULTADOS : Resultado.EXITOSO);
        return lista;
    }

    public Historias.Contenido contenido(long id, Actor actor) {
        Long historiaId = documentos.buscarHistoriaId(id).orElse(null);
        if (actor.identidad().rol() != Perfil.MEDICO) {
            auditoria.registrar(actor, Accion.CONSULTAR_DOCUMENTO, historiaId, id, Resultado.DENEGADO);
            throw Problema.denegado();
        }
        var documento = documentos.contenido(id).orElse(null);
        if (documento == null) {
            auditoria.registrar(actor, Accion.CONSULTAR_DOCUMENTO, historiaId, id, Resultado.NO_ENCONTRADO);
            throw Problema.ausente("No se encontró el documento clínico.");
        }
        if (documento.estado() == EstadoDocumento.PENDIENTE_INDEXACION) {
            auditoria.registrar(actor, Accion.CONSULTAR_DOCUMENTO, historiaId, id, Resultado.NO_DISPONIBLE);
            throw Problema.pendiente();
        }
        auditoria.registrar(actor, Accion.CONSULTAR_DOCUMENTO, historiaId, id, Resultado.EXITOSO);
        return documento;
    }
}
