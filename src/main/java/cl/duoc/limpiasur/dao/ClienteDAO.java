package cl.duoc.limpiasur.dao;

import cl.duoc.limpiasur.model.Cliente;
import java.util.List;

public interface ClienteDAO {

    List<Cliente> obtenerTodos() throws PersistenciaException;

    void insertar(Cliente cliente) throws PersistenciaException;

    void actualizar(Cliente cliente) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}