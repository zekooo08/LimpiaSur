package cl.duoc.limpiasur.model;

public enum EstadoPrenda {

    RECEPCIONADA("Recepcionada"),
    EN_PROCESO("En proceso"),
    LISTA_PARA_RETIRO("Lista para retiro"),
    ENTREGADA("Entregada");

    private final String etiqueta;

    EstadoPrenda(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public boolean puedeAvanzar() {
        return this != ENTREGADA;
    }

    public EstadoPrenda siguiente() {
        return switch (this) {
            case RECEPCIONADA -> EN_PROCESO;
            case EN_PROCESO -> LISTA_PARA_RETIRO;
            case LISTA_PARA_RETIRO -> ENTREGADA;
            case ENTREGADA -> throw new IllegalStateException("La prenda ya fue entregada y no puede avanzar de estado.");
        };
    }

    public static EstadoPrenda desdeEtiqueta(String texto) {
        if (texto != null) {
            for (EstadoPrenda estado : values()) {
                if (estado.etiqueta.equalsIgnoreCase(texto.trim())) {
                    return estado;
                }
            }
        }
        throw new IllegalArgumentException("Estado de prenda no válido: " + texto);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}