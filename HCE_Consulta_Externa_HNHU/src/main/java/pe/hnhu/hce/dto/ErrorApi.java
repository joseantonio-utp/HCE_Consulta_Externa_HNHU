package pe.hnhu.hce.dto;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public record ErrorApi(int estado, String mensaje) {
    public static void escribir(HttpServletResponse response, ObjectMapper json, int estado, String mensaje)
            throws IOException {
        response.setStatus(estado);
        response.setContentType("application/json");
        json.writeValue(response.getOutputStream(), new ErrorApi(estado, mensaje));
    }
}
