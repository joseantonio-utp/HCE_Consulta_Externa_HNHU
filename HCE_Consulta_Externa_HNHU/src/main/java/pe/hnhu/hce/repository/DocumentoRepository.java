package pe.hnhu.hce.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pe.hnhu.hce.dto.Historias;
import pe.hnhu.hce.entity.DocumentoClinico;

public interface DocumentoRepository extends JpaRepository<DocumentoClinico, Long> {
    @Query("""
        select new pe.hnhu.hce.dto.Historias$Documento(d.id, d.titulo, d.fecha, d.estado)
        from DocumentoClinico d where d.historia.id = :id order by d.fecha, d.id
        """)
    List<Historias.Documento> listar(long id);

    @Query("select d.historia.id from DocumentoClinico d where d.id = :id")
    Optional<Long> buscarHistoriaId(long id);

    @Query("""
        select new pe.hnhu.hce.dto.Historias$Contenido(d.id, d.titulo, d.fecha, d.estado, d.contenido)
        from DocumentoClinico d where d.id = :id
        """)
    Optional<Historias.Contenido> contenido(long id);

    @Query("""
        select new pe.hnhu.hce.dto.Historias$Contenido(d.id, d.titulo, d.fecha, d.estado, d.contenido)
        from DocumentoClinico d where d.historia.id = :id order by d.fecha, d.id
        """)
    List<Historias.Contenido> paraImpresion(long id);
}
