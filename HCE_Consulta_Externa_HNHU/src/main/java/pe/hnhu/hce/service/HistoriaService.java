package pe.hnhu.hce.service;

import java.util.EnumMap;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import pe.hnhu.hce.dto.Historias;
import pe.hnhu.hce.dto.Pagina;
import pe.hnhu.hce.entity.EstadoDocumento;
import pe.hnhu.hce.entity.EstadoHistoria;
import pe.hnhu.hce.entity.Perfil;
import pe.hnhu.hce.repository.DocumentoRepository;
import pe.hnhu.hce.repository.HistoriaRepository;
import pe.hnhu.hce.security.Actor;

@Service
public class HistoriaService {
    private final HistoriaRepository historias;
    private final DocumentoRepository documentos;

    public HistoriaService(HistoriaRepository historias, DocumentoRepository documentos) {
        this.historias = historias;
        this.documentos = documentos;
    }

    public Pagina<Historias.Fila> buscar(String q, int pagina, int tamano, Actor actor) {
        var resultados = historias.buscar(q.strip(), FiltroTexto.contiene(q), PageRequest.of(pagina, tamano));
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
        return historias.detalle(id)
                .orElseThrow(() -> Problema.ausente("No se encontró la historia clínica."));
    }

    public List<Historias.Documento> documentos(long id, Actor actor) {
        if (!historias.existsById(id)) {
            throw Problema.ausente("No se encontró la historia clínica.");
        }
        return documentos.listar(id);
    }

    public Historias.Contenido contenido(long id, Actor actor) {
        if (actor.identidad().rol() != Perfil.MEDICO) {
            throw Problema.denegado();
        }
        var documento = documentos.contenido(id)
                .orElseThrow(() -> Problema.ausente("No se encontró el documento clínico."));
        if (documento.estado() == EstadoDocumento.PENDIENTE_INDEXACION) {
            throw Problema.pendiente();
        }
        return documento;
    }
}