package pe.hnhu.hce.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pe.hnhu.hce.dto.Guias;
import pe.hnhu.hce.entity.CategoriaGuia;
import pe.hnhu.hce.entity.Guia;

public interface GuiaRepository extends JpaRepository<Guia, Long> {
    @Query("""
        select new pe.hnhu.hce.dto.Guias$Fila(g.id, g.titulo, g.categoria, g.version, g.fechaVigencia)
        from Guia g
        where (:categoria is null or g.categoria = :categoria) and g.titulo like :patron escape '!'
        order by g.fechaVigencia desc, g.id desc
        """)
    Page<Guias.Fila> buscar(CategoriaGuia categoria, String patron, Pageable pagina);

    @Query("select g.archivoPdf from Guia g where g.id = :id")
    Optional<byte[]> buscarPdf(long id);
}
