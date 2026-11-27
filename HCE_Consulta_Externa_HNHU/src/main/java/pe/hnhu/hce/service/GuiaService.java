package pe.hnhu.hce.service;

import java.io.IOException;
import org.apache.pdfbox.Loader;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import pe.hnhu.hce.dto.Guias;
import pe.hnhu.hce.dto.Pagina;
import pe.hnhu.hce.entity.*;
import pe.hnhu.hce.repository.GuiaRepository;
import pe.hnhu.hce.security.Actor;

@Service
public class GuiaService {
    private final GuiaRepository guias;
    private final AuditoriaService auditoria;
    private final TransactionTemplate transaccion;

    public GuiaService(GuiaRepository guias, AuditoriaService auditoria, PlatformTransactionManager manager) {
        this.guias = guias;
        this.auditoria = auditoria;
        this.transaccion = new TransactionTemplate(manager);
    }

    public Pagina<Guias.Fila> buscar(CategoriaGuia categoria, String q, int pagina, int tamano) {
        return Pagina.desde(guias.buscar(categoria, FiltroTexto.contiene(q), PageRequest.of(pagina, tamano)));
    }

    public Guias.Fila subir(Guias.Alta datos, Actor actor) {
        if (actor.identidad().rol() == Perfil.MEDICO) {
            auditoria.registrar(actor, Accion.SUBIR_GUIA, null, null, Resultado.DENEGADO);
            throw Problema.denegado();
        }
        try {
            var pdf = validarPdf(datos);
            return transaccion.execute(status -> {
                var guia = new Guia(datos.titulo().strip(), datos.categoria(), datos.version().strip(),
                        datos.fechaVigencia(), pdf);
                long id = guias.saveAndFlush(guia).getId();
                auditoria.registrar(actor, Accion.SUBIR_GUIA, null, id, Resultado.EXITOSO);
                return new Guias.Fila(id, datos.titulo().strip(), datos.categoria(),
                        datos.version().strip(), datos.fechaVigencia());
            });
        } catch (DataIntegrityViolationException error) {
            auditoria.registrar(actor, Accion.SUBIR_GUIA, null, null, Resultado.ERROR);
            throw Problema.conflicto("Ya existe una guía con ese título, categoría y versión.");
        } catch (Problema error) {
            auditoria.registrar(actor, Accion.SUBIR_GUIA, null, null, error.resultado());
            throw error;
        }
    }

    private byte[] validarPdf(Guias.Alta datos) {
        try {
            byte[] bytes = datos.archivo().getBytes();
            if (bytes.length < 5 || bytes[0] != '%' || bytes[1] != 'P' || bytes[2] != 'D'
                    || bytes[3] != 'F' || bytes[4] != '-') {
                throw Problema.invalido("Selecciona un PDF válido.");
            }
            try (var pdf = Loader.loadPDF(bytes)) {
                if (pdf.isEncrypted() || pdf.getNumberOfPages() == 0) {
                    throw Problema.invalido("El PDF debe tener páginas y estar libre de contraseña.");
                }
            }
            return bytes;
        } catch (IOException error) {
            throw Problema.invalido("El PDF no se pudo leer o está protegido.");
        }
    }

    public byte[] descargar(long id, Actor actor) {
        var archivo = guias.buscarPdf(id);
        auditoria.registrar(actor, Accion.DESCARGAR_GUIA, null, id,
                archivo.isPresent() ? Resultado.EXITOSO : Resultado.NO_ENCONTRADO);
        return archivo.orElseThrow(() -> Problema.ausente("No se encontró la guía."));
    }
}
