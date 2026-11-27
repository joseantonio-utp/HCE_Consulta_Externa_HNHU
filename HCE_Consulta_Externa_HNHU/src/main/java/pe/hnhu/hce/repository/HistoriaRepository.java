package pe.hnhu.hce.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pe.hnhu.hce.dto.Historias;
import pe.hnhu.hce.entity.EstadoHistoria;
import pe.hnhu.hce.entity.HistoriaClinica;

public interface HistoriaRepository extends JpaRepository<HistoriaClinica, Long> {
    @Query("""
        select new pe.hnhu.hce.dto.Historias$Fila(
            h.id, h.numero, p.dni, p.nombres, p.apellidos, h.servicio, h.estado)
        from HistoriaClinica h join h.paciente p
        where h.numero = :q or p.dni = :q or p.apellidos like :patron escape '!'
        order by p.apellidos, p.nombres, h.id
        """)
    Page<Historias.Fila> buscar(String q, String patron, Pageable pagina);

    @Query("""
        select new pe.hnhu.hce.dto.Historias$Detalle(
            h.id, h.numero, p.dni, p.nombres, p.apellidos, p.fechaNacimiento, h.servicio, h.estado)
        from HistoriaClinica h join h.paciente p where h.id = :id
        """)
    Optional<Historias.Detalle> detalle(long id);

    interface TotalEstado {
        EstadoHistoria getEstado();
        long getTotal();
    }

    @Query("select h.estado as estado, count(h) as total from HistoriaClinica h group by h.estado")
    List<TotalEstado> contarEstados();
}
