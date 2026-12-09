package cl.duoc.limpiasur.repository;

import cl.duoc.limpiasur.dao.ClienteDAO;
import cl.duoc.limpiasur.dao.PersistenciaException;
import cl.duoc.limpiasur.model.Cliente;

import java.util.List;

public class ClienteRepository {

    private final ClienteDAO dao;

    public ClienteRepository(ClienteDAO dao) {
        this.dao = dao;
    }
    public List<Cliente> obtenerTodos() throws PersistenciaException {
        return dao.obtenerTodos();
    }

    public void insertar(Cliente cliente) throws PersistenciaException {
        dao.insertar(cliente);
    }
    public void actualizar(Cliente cliente) throws PersistenciaException {
        dao.actualizar(cliente);
    }
    public void eliminar(int id) throws PersistenciaException {
        dao.eliminar(id);
    }
}
