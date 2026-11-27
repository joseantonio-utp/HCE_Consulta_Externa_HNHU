package pe.hnhu.hce.service;

import com.lowagie.text.DocumentException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.HexFormat;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.hnhu.hce.entity.*;
import pe.hnhu.hce.repository.DocumentoRepository;
import pe.hnhu.hce.repository.HistoriaRepository;
import pe.hnhu.hce.security.Actor;

@Service
public class ImpresionService {
    private final HistoriaRepository historias;
    private final DocumentoRepository documentos;
    private final AuditoriaService auditoria;
    private final HistoriaPdf pdf;
    private final SecureRandom random = new SecureRandom();

    public ImpresionService(HistoriaRepository historias, DocumentoRepository documentos, AuditoriaService auditoria,
                             HistoriaPdf pdf) {
        this.historias = historias;
        this.documentos = documentos;
        this.auditoria = auditoria;
        this.pdf = pdf;
    }

    @Transactional(noRollbackFor = Problema.class)
    public byte[] emitir(long id, Actor actor) {
        if (actor.identidad().rol() != Perfil.MEDICO) {
            auditoria.registrar(actor, Accion.IMPRIMIR_HISTORIA, id, null, Resultado.DENEGADO);
            throw Problema.denegado();
        }
        var historia = historias.detalle(id).orElseThrow(() -> {
            auditoria.registrar(actor, Accion.IMPRIMIR_HISTORIA, id, null, Resultado.NO_ENCONTRADO);
            return Problema.ausente("No se encontró la historia clínica.");
        });

        byte[] aleatorio = new byte[12];
        random.nextBytes(aleatorio);
        String codigo = HexFormat.of().withUpperCase().formatHex(aleatorio);
        Instant emision = Instant.now();
        try {
            byte[] bytes = pdf.generar(historia, documentos.paraImpresion(id), actor.identidad().usuario(), emision, codigo);
            String huella = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
            auditoria.registrarImpresion(actor, id, codigo, huella, emision);
            return bytes;
        } catch (DocumentException | NoSuchAlgorithmException error) {
            throw new IllegalStateException("No se pudo generar el PDF.", error);
        }
    }
}
