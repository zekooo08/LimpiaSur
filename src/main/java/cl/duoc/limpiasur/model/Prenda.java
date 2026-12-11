package cl.duoc.limpiasur.model;

public abstract class Prenda implements ServicioTextil {

    public static final int URGENCIA_MINIMA = 1;
    public static final int URGENCIA_MAXIMA = 15;
    private static final String PATRON_TICKET = "^[A-Z]{2}\\d{4}$";

    private int id;
    private String codigoTicket;
    private Cliente cliente;
    private String descripcion;
    private String colorPrincipal;
    private double peso;
    private int urgenciaDias;
    private EstadoPrenda estado;

    protected Prenda(String codigoTicket, Cliente cliente, String descripcion,
                     String colorPrincipal, double peso, int urgenciaDias) {
        setCodigoTicket(codigoTicket);
        setCliente(cliente);
        setDescripcion(descripcion);
        setColorPrincipal(colorPrincipal);
        setPeso(peso);
        setUrgenciaDias(urgenciaDias);
        this.estado = EstadoPrenda.RECEPCIONADA;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigoTicket() {
        return codigoTicket;
    }

    public void setCodigoTicket(String codigoTicket) {
        if (codigoTicket == null || !codigoTicket.trim().matches(PATRON_TICKET)) {
            throw new IllegalArgumentException(
                    "El código de ticket debe tener 2 letras mayúsculas seguidas de 4 dígitos (ej: TK0104)."
            );
        }
        this.codigoTicket = codigoTicket.trim();
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Debe seleccionar un cliente.");
        }
        this.cliente = cliente;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("La descripción de la prenda no puede estar vacía.");
        }
        this.descripcion = descripcion.trim();
    }

    public String getColorPrincipal() {
        return colorPrincipal;
    }

    public void setColorPrincipal(String colorPrincipal) {
        if (colorPrincipal == null || colorPrincipal.isBlank()) {
            throw new IllegalArgumentException("El color principal no puede estar vacío.");
        }
        this.colorPrincipal = colorPrincipal.trim();
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        if (peso <= 0 || peso > PESO_MAXIMO_TAMBOR) {
            throw new IllegalArgumentException(
                    "El peso debe ser mayor que 0 y hasta " + (int) PESO_MAXIMO_TAMBOR + " kg (capacidad máxima del tambor)."
            );
        }
        this.peso = peso;
    }

    public int getUrgenciaDias() {
        return urgenciaDias;
    }

    public void setUrgenciaDias(int urgenciaDias) {
        if (urgenciaDias < URGENCIA_MINIMA || urgenciaDias > URGENCIA_MAXIMA) {
            throw new IllegalArgumentException("La urgencia debe estar entre 1 y 15 días.");
        }
        this.urgenciaDias = urgenciaDias;
    }

    public EstadoPrenda getEstado() {
        return estado;
    }

    public void setEstado(EstadoPrenda estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado de la prenda no puede ser nulo.");
        }
        this.estado = estado;
    }

    public void avanzarEstado() {
        this.estado = this.estado.siguiente();
    }

    @Override
    public boolean esPesoValidoParaTambor() {
        return peso > 0 && peso <= PESO_MAXIMO_TAMBOR;
    }

    @Override
    public boolean esEntregaExpress() {
        return urgenciaDias <= DIAS_EXPRESS;
    }

    @Override
    public double calcularRecargoExpress() {
        return esEntregaExpress() ? calcularCostoBase() * RECARGO_EXPRESS : 0;
    }

    @Override
    public double calcularCostoEstimado() {
        return calcularCostoBase() + calcularRecargoExpress();
    }

    public double calcularCostoEstimado(double porcentajeDescuento) {
        if (porcentajeDescuento < 0 || porcentajeDescuento > 50) {
            throw new IllegalArgumentException("El porcentaje de descuento debe estar entre 0 y 50.");
        }
        double total = calcularCostoEstimado();
        return total - (total * (porcentajeDescuento / 100.0));
    }

    public abstract String getTipo();

    public abstract int getCapacidadMaxima();

    public abstract double calcularCostoBase();
}