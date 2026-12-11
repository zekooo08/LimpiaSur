package cl.duoc.limpiasur.model;

import java.util.List;

public class RopaCamaHogar extends Prenda {

    public static final String TIPO = "Ropa de cama y hogar";
    public static final int CAPACIDAD_MAXIMA = 8;
    public static final List<String> TAMANOS_VALIDOS = List.of("Plaza y media", "Dos plazas", "King");

    private static final double COSTO_PLAZA_Y_MEDIA = 9000;
    private static final double COSTO_DOS_PLAZAS = 12000;
    private static final double COSTO_KING = 15000;
    private static final double RECARGO_DESMANCHADO = 3000;

    private String tamano;
    private boolean desmanchadoProfundo;

    public RopaCamaHogar(String codigoTicket, Cliente cliente, String descripcion,
                         String colorPrincipal, double peso, int urgenciaDias,
                         String tamano, boolean desmanchadoProfundo) {
        super(codigoTicket, cliente, descripcion, colorPrincipal, peso, urgenciaDias);
        setTamano(tamano);
        this.desmanchadoProfundo = desmanchadoProfundo;
    }

    public String getTamano() {
        return tamano;
    }

    public void setTamano(String tamano) {
        if (tamano == null || !TAMANOS_VALIDOS.contains(tamano.trim())) {
            throw new IllegalArgumentException("Tamaño no válido. Seleccione Plaza y media, Dos plazas o King.");
        }
        this.tamano = tamano.trim();
    }

    public boolean isDesmanchadoProfundo() {
        return desmanchadoProfundo;
    }

    public void setDesmanchadoProfundo(boolean desmanchadoProfundo) {
        this.desmanchadoProfundo = desmanchadoProfundo;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int getCapacidadMaxima() {
        return CAPACIDAD_MAXIMA;
    }
    @Override
    public double calcularCostoBase() {
        double costo = switch (tamano) {
            case "Plaza y media" -> COSTO_PLAZA_Y_MEDIA;
            case "Dos plazas" -> COSTO_DOS_PLAZAS;
            case "King" -> COSTO_KING;
            default -> throw new IllegalStateException("Tamaño no soportado: " + tamano);
        };
        if (desmanchadoProfundo) {
            costo += RECARGO_DESMANCHADO;
        }
        return costo;
    }
}