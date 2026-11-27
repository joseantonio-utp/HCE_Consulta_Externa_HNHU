package pe.hnhu.hce.controller;

import org.springframework.http.*;

final class PdfRespuesta {
    private PdfRespuesta() {}

    static ResponseEntity<byte[]> adjunto(String nombre, byte[] bytes) {
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).contentLength(bytes.length)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(nombre).build().toString())
                .cacheControl(CacheControl.noStore())
                .body(bytes);
    }
}
