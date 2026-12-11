package cl.duoc.limpiasur.model;

import java.util.List;

public class PrendaDelicada extends Prenda {

    public static final String TIPO = "Prenda delicada o formal";
    public static final int CAPACIDAD_MAXIMA = 6;
    public static final List<String> CUIDADOS_VALIDOS = List.of("Lavado en seco", "Vapor", "Delicado a mano");
    public static final List<String> FRAGILIDADES_VALIDAS = List.of("Bajo", "Medio", "Alto");

    private static final double COSTO_LAVADO_SECO = 11000;
    private static final double COSTO_VAPOR = 8500;
    private static final double COSTO_DELICADO_MANO = 7500;
    private static final double RECARGO_MEDIO = 2500;
    private static final double RECARGO_ALTO = 5000;

    private String tipoCuidado;
    private String nivelFragilidad;

    public PrendaDelicada(String codigoTicket, Cliente cliente, String descripcion,
                          String colorPrincipal, double peso, int urgenciaDias,
                          String tipoCuidado, String nivelFragilidad) {
        super(codigoTicket, cliente, descripcion, colorPrincipal, peso, urgenciaDias);
        setTipoCuidado(tipoCuidado);
        setNivelFragilidad(nivelFragilidad);
    }

    public String getTipoCuidado() {
        return tipoCuidado;
    }

    public void setTipoCuidado(String tipoCuidado) {
        if (tipoCuidado == null || !CUIDADOS_VALIDOS.contains(tipoCuidado.trim())) {
            throw new IllegalArgumentException(
                    "Tipo de cuidado no válido. Seleccione Lavado en seco, Vapor o Delicado a mano."
            );
        }
        this.tipoCuidado = tipoCuidado.trim();
    }

    public String getNivelFragilidad() {
        return nivelFragilidad;
    }

    public void setNivelFragilidad(String nivelFragilidad) {
        if (nivelFragilidad == null || !FRAGILIDADES_VALIDAS.contains(nivelFragilidad.trim())) {
            throw new IllegalArgumentException("Nivel de fragilidad no válido. Seleccione Bajo, Medio o Alto.");
        }
        this.nivelFragilidad = nivelFragilidad.trim();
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
        double costo = switch (tipoCuidado) {
            case "Lavado en seco" -> COSTO_LAVADO_SECO;
            case "Vapor" -> COSTO_VAPOR;
            case "Delicado a mano" -> COSTO_DELICADO_MANO;
            default -> throw new IllegalStateException("Tipo de cuidado no soportado: " + tipoCuidado);
        };
        costo += switch (nivelFragilidad) {
            case "Medio" -> RECARGO_MEDIO;
            case "Alto" -> RECARGO_ALTO;
            default -> 0;
        };
        return costo;
    }
}