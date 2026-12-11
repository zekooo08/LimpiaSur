package cl.duoc.limpiasur.repository;

import cl.duoc.limpiasur.dao.PersistenciaException;
import cl.duoc.limpiasur.dao.PrendaDAO;
import cl.duoc.limpiasur.model.EstadoPrenda;
import cl.duoc.limpiasur.model.Prenda;

import java.util.List;

public class PrendaRepository {

    private final PrendaDAO dao;

    public PrendaRepository(PrendaDAO dao) {
        this.dao = dao;
    }
    public static final int MAX_PRENDAS_POR_CLIENTE = 5;
    public List<Prenda> obtenerTodos() throws PersistenciaException {
        return dao.obtenerTodos();
    }

    public void insertar(Prenda prenda) throws PersistenciaException {
        dao.insertar(prenda);
    }

    public void actualizar(Prenda prenda) throws PersistenciaException {
        dao.actualizar(prenda);
    }

    public void actualizarEstado(int id, EstadoPrenda nuevoEstado) throws PersistenciaException {
        dao.actualizarEstado(id, nuevoEstado);
    }

    public void eliminar(int id) throws PersistenciaException {
        dao.eliminar(id);
    }
}