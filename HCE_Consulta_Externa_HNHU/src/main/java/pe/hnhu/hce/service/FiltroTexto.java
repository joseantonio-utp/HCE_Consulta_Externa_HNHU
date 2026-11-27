package pe.hnhu.hce.service;

final class FiltroTexto {
    private FiltroTexto() {}

    static String contiene(String texto) {
        return "%" + texto.strip().replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
    }
}
