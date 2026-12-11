package cl.duoc.limpiasur.model;

import java.util.Objects;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
public class Cliente {

    private int id;
    private String rut;
    private String nombreCompleto;
    private String telefono;
    private final List<Prenda> prendas = new ArrayList<>();

    public Cliente(String rut, String nombreCompleto, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador del cliente no puede ser negativo.");
        }
        this.id = id;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT del cliente no puede estar vacío.");
        }
        String limpio = rut.trim().replace(".", "").toUpperCase();
        if (!limpio.matches("\\d{7,8}-[\\dK]")) {
            throw new IllegalArgumentException("El RUT debe tener el formato 18456789-K.");
        }
        this.rut = limpio;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre completo del cliente no puede estar vacío.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("\\d{9}")) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos.");
        }
        this.telefono = telefono.trim();
    }
    public List<Prenda> getPrendas() {
        return Collections.unmodifiableList(prendas);
    }

    public void agregarPrenda(Prenda prenda) {
        if (prenda == null) {
            throw new IllegalArgumentException("La prenda no puede ser nula.");
        }
        if (!prendas.contains(prenda)) {
            prendas.add(prenda);
        }
    }

    public boolean quitarPrenda(int idPrenda) {
        Iterator<Prenda> it = prendas.iterator();
        while (it.hasNext()) {
            if (it.next().getId() == idPrenda) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    public List<Prenda> getPrendasPendientes() {
        return prendas.stream()
                .filter(p -> p.getEstado() != EstadoPrenda.ENTREGADA)
                .toList();
    }

    public boolean tienePrendasPendientes() {
        return !getPrendasPendientes().isEmpty();
    }

    public double calcularTotalPendiente() {
        double total = 0;
        for (Prenda p : getPrendasPendientes()) {
            total += p.calcularCostoEstimado();
        }
        return total;
    }
    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cliente otro)) return false;
        if (id > 0 && otro.id > 0) {
            return id == otro.id;
        }
        return Objects.equals(rut, otro.rut);
    }

    @Override
    public int hashCode() {
        return id > 0 ? Integer.hashCode(id) : Objects.hash(rut);
    }
}