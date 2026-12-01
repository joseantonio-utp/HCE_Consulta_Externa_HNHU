package pe.hnhu.hce.service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Component;

import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfTemplate;
import com.lowagie.text.pdf.PdfWriter;

import pe.hnhu.hce.dto.Historias;

@Component
public class HistoriaPdf {
    private static final Color TINTA = new Color(22, 44, 56);
    private static final Color TEXTO_SECUNDARIO = new Color(67, 88, 99);
    private static final Color PRIMARIO = new Color(0, 98, 104);
    private static final Color BORDE = new Color(215, 226, 230);
    private static final Color FONDO = new Color(234, 243, 245);
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private static final DateTimeFormatter EMISION = DateTimeFormatter
            .ofPattern("dd/MM/uuuu HH:mm:ss 'Lima'", Locale.ROOT).withZone(AuditoriaService.LIMA);
    private final BaseFont regular;
    private final BaseFont negrita;

    public HistoriaPdf() throws IOException, DocumentException {
        regular = fuente("LiberationSans-Regular.ttf");
        negrita = fuente("LiberationSans-Bold.ttf");
    }

    private BaseFont fuente(String recurso) throws IOException, DocumentException {
        try (var stream = HistoriaPdf.class.getResourceAsStream("/liberation/" + recurso)) {
            if (stream == null) throw new IOException("Fuente no disponible.");
            return BaseFont.createFont(recurso, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, true, stream.readAllBytes(), null);
        }
    }

    public byte[] generar(Historias.Detalle historia, List<Historias.Contenido> documentos,
                          String usuario, Instant emision, String codigo) throws DocumentException {
        var salida = new ByteArrayOutputStream();
        var pdf = new Document(PageSize.A4, 52, 52, 85, 65);
        try {
            var writer = PdfWriter.getInstance(pdf, salida);
            writer.setPageEvent(new Margenes(codigo, historia.numero()));
            pdf.addTitle("Historia clínica " + historia.numero());
            pdf.addCreator("HCE Consulta Externa");
            pdf.open();

            rotulo(pdf, "CONSULTA EXTERNA");
            titulo(pdf, "Historia clínica");
            pdf.add(new Paragraph(historia.numero(), new Font(negrita, 21, Font.NORMAL, PRIMARIO)));
            cabeceraFicha(pdf, historia, usuario, emision, documentos.size());

            pdf.newPage();
            rotulo(pdf, historia.numero());
            titulo(pdf, "Índice de documentos");
            if (documentos.isEmpty()) {
                pdf.add(new Paragraph("Esta historia todavía no tiene documentos registrados.", normal(12)));
            } else {
                indice(pdf, documentos);
            }
            for (var doc : documentos) {
                pdf.newPage();
                rotulo(pdf, "DOCUMENTO CLÍNICO");
                var titulo = new Paragraph(new Chunk(doc.titulo(), new Font(negrita, 24, Font.NORMAL, TINTA))
                        .setLocalDestination(destino(doc)));
                titulo.setSpacingAfter(14);
                pdf.add(titulo);
                pdf.add(new Paragraph(FECHA.format(doc.fecha()) + "  |  " + estado(doc), normal(10)));
                var cuerpo = new Paragraph(doc.contenido() != null ? doc.contenido()
                        : "Contenido pendiente de indexación.", normal(12));
                cuerpo.setLeading(18);
                cuerpo.setSpacingBefore(19);
                pdf.add(cuerpo);
            }
        } finally {
            pdf.close();
        }
        return salida.toByteArray();
    }

    private void rotulo(Document pdf, String texto) throws DocumentException {
        var label = new Paragraph(texto, new Font(negrita, 10, Font.NORMAL, PRIMARIO));
        label.setSpacingAfter(8);
        pdf.add(label);
    }

    private void titulo(Document pdf, String texto) throws DocumentException {
        var title = new Paragraph(texto, new Font(negrita, 32, Font.NORMAL, TINTA));
        title.setSpacingAfter(9);
        pdf.add(title);
    }

    private void cabeceraFicha(Document pdf, Historias.Detalle h, String usuario, Instant emision, int total)
            throws DocumentException {
        var tabla = new PdfPTable(new float[] {1, 1});
        tabla.setWidthPercentage(100);
        tabla.setSpacingBefore(30);
        ficha(tabla, "Apellidos y nombres", h.apellidos() + ", " + h.nombres());
        ficha(tabla, "DNI", h.dni());
        ficha(tabla, "Fecha de nacimiento", FECHA.format(h.nacimiento()));
        ficha(tabla, "Servicio", h.servicio());
        ficha(tabla, "Estado de digitalización", switch (h.estado()) {
            case DIGITALIZADO -> "Digitalizado";
            case PARCIAL -> "Parcial";
            case PENDIENTE_INDEXACION -> "Pendiente de indexación";
        });
        ficha(tabla, "Documentos", String.valueOf(total));
        ficha(tabla, "Fecha y hora de emisión", EMISION.format(emision));
        ficha(tabla, "Usuario que imprime", usuario);
        pdf.add(tabla);
    }

    private void ficha(PdfPTable tabla, String label, String valor) {
        var celda = new PdfPCell();
        celda.setBorderColor(BORDE);
        celda.setPadding(12);
        celda.addElement(new Paragraph(label, new Font(regular, 10, Font.NORMAL, TEXTO_SECUNDARIO)));
        var parrafo = new Paragraph(valor, new Font(negrita, 12, Font.NORMAL, TINTA));
        parrafo.setSpacingBefore(4);
        celda.addElement(parrafo);
        tabla.addCell(celda);
    }

    private void indice(Document pdf, List<Historias.Contenido> docs) throws DocumentException {
        var tabla = new PdfPTable(new float[] {0.4f, 2.6f, 1.05f, 1.6f});
        tabla.setWidthPercentage(100);
        tabla.setSpacingBefore(15);
        tabla.setHeaderRows(1);
        for (String label : List.of("N.º", "Documento", "Fecha", "Estado")) {
            tabla.addCell(celda(new Phrase(label, new Font(negrita, 10, Font.NORMAL, TINTA)), FONDO));
        }
        for (int i = 0; i < docs.size(); i++) {
            var doc = docs.get(i);
            tabla.addCell(celda(new Phrase(String.valueOf(i + 1), normal(10)), Color.WHITE));
            var vinculo = new Chunk(doc.titulo(), new Font(negrita, 10, Font.NORMAL, PRIMARIO))
                    .setLocalGoto(destino(doc));
            tabla.addCell(celda(new Phrase(vinculo), Color.WHITE));
            tabla.addCell(celda(new Phrase(FECHA.format(doc.fecha()), normal(10)), Color.WHITE));
            tabla.addCell(celda(new Phrase(estado(doc), normal(10)), Color.WHITE));
        }
        pdf.add(tabla);
    }

    private PdfPCell celda(Phrase frase, Color fondo) {
        var cell = new PdfPCell(frase);
        cell.setPadding(9);
        cell.setBorderColor(BORDE);
        cell.setBackgroundColor(fondo);
        return cell;
    }

    private String estado(Historias.Contenido doc) {
        return switch (doc.estado()) {
            case DISPONIBLE -> "Disponible";
            case PENDIENTE_INDEXACION -> "Pendiente de indexación";
        };
    }

    private String destino(Historias.Contenido doc) { return "documento-" + doc.id(); }
    private Font normal(float tamano) { return new Font(regular, tamano, Font.NORMAL, TINTA); }

    private final class Margenes extends PdfPageEventHelper {
        private final String codigo;
        private final String historia;
        private PdfTemplate paginas;

        Margenes(String codigo, String historia) {
            this.codigo = codigo;
            this.historia = historia;
        }

        @Override
        public void onOpenDocument(PdfWriter writer, Document document) {
            paginas = writer.getDirectContent().createTemplate(38, 14);
        }

        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            var lienzo = writer.getDirectContent();
            float inicio = document.left();
            float fin = document.right();
            float alto = document.getPageSize().getHeight();
            lienzo.setColorStroke(BORDE);
            lienzo.setLineWidth(0.7f);
            lienzo.moveTo(inicio, alto - 64);
            lienzo.lineTo(fin, alto - 64);
            lienzo.moveTo(inicio, 51);
            lienzo.lineTo(fin, 51);
            lienzo.stroke();

            var rotulo = new Font(negrita, 9, Font.NORMAL, PRIMARIO);
            var pie = new Font(regular, 9, Font.NORMAL, TEXTO_SECUNDARIO);
            ColumnText.showTextAligned(lienzo, Element.ALIGN_LEFT,
                    new Phrase("HOSPITAL NACIONAL HIPÓLITO UNANUE", rotulo), inicio, alto - 49, 0);
            ColumnText.showTextAligned(lienzo, Element.ALIGN_RIGHT, new Phrase(historia, pie), fin, alto - 49, 0);
            ColumnText.showTextAligned(lienzo, Element.ALIGN_RIGHT,
                    new Phrase("Página " + writer.getPageNumber() + " de", pie), fin - 25, 35, 0);
            lienzo.addTemplate(paginas, fin - 22, 35);
        }

        @Override
        public void onCloseDocument(PdfWriter writer, Document document) {
            ColumnText.showTextAligned(paginas, Element.ALIGN_LEFT,
                    new Phrase(String.valueOf(writer.getPageNumber() - 1), new Font(regular, 9, Font.NORMAL, TEXTO_SECUNDARIO)),
                    0, 0, 0);
        }
    }
}
