package pe.hnhu.hce.dto;

import java.util.List;
import org.springframework.data.domain.Page;

public record Pagina<T>(List<T> elementos, int pagina, int tamano, long total, int paginas) {
    public static <T> Pagina<T> desde(Page<T> page) {
        return new Pagina<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }
}
