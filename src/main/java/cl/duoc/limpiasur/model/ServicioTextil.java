package cl.duoc.limpiasur.model;

/**
 * Comportamiento común a todos los tipos de prenda (C3):
 * recargo por entrega express y validación de peso máximo en tambor.
 */
public interface ServicioTextil {

    double PESO_MAXIMO_TAMBOR = 30.0;
    int DIAS_EXPRESS = 2;
    double RECARGO_EXPRESS = 0.20;

    boolean esPesoValidoParaTambor();

    boolean esEntregaExpress();

    double calcularRecargoExpress();

    double calcularCostoEstimado();
}