package pe.edu.upeu.repository;

import pe.edu.upeu.model.Cliente;
import java.util.List;

public interface ClienteRepository {
    List<Cliente> listarClientes();
    void guardarCliente(Cliente cliente);
    void modificarCliente(Cliente cliente);
    void eliminarCliente(int idCliente);
}