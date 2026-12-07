package cl.duoc.limpiasur.dao;

import cl.duoc.limpiasur.model.EstadoPrenda;
import cl.duoc.limpiasur.model.Prenda;
import java.util.List;

public interface PrendaDAO {

    List<Prenda> obtenerTodos() throws PersistenciaException;

    void insertar(Prenda prenda) throws PersistenciaException;

    void actualizar(Prenda prenda) throws PersistenciaException;

    void actualizarEstado(int id, EstadoPrenda nuevoEstado) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}