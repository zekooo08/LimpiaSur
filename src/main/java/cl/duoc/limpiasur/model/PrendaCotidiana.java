package cl.duoc.limpiasur.model;

import java.util.List;

public class PrendaCotidiana extends Prenda {

    public static final String TIPO = "Prenda cotidiana";
    public static final int CAPACIDAD_MAXIMA = 12;
    public static final List<String> TELAS_VALIDAS = List.of("Algodón", "Poliéster", "Mezcla");

    private static final double COSTO_BASE = 4500;
    private static final double COSTO_POR_MANCHA = 800;

    private String tipoTela;
    private int cantidadManchas;

    public PrendaCotidiana(String codigoTicket, Cliente cliente, String descripcion,
                           String colorPrincipal, double peso, int urgenciaDias,
                           String tipoTela, int cantidadManchas) {
        super(codigoTicket, cliente, descripcion, colorPrincipal, peso, urgenciaDias);
        setTipoTela(tipoTela);
        setCantidadManchas(cantidadManchas);
    }

    public String getTipoTela() {
        return tipoTela;
    }

    public void setTipoTela(String tipoTela) {
        if (tipoTela == null || !TELAS_VALIDAS.contains(tipoTela.trim())) {
            throw new IllegalArgumentException("Tipo de tela no válido. Seleccione Algodón, Poliéster o Mezcla.");
        }
        this.tipoTela = tipoTela.trim();
    }

    public int getCantidadManchas() {
        return cantidadManchas;
    }

    public void setCantidadManchas(int cantidadManchas) {
        if (cantidadManchas < 0 || cantidadManchas > 10) {
            throw new IllegalArgumentException("La cantidad de manchas difíciles debe estar entre 0 y 10.");
        }
        this.cantidadManchas = cantidadManchas;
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
        return COSTO_BASE + (cantidadManchas * COSTO_POR_MANCHA);
    }
}