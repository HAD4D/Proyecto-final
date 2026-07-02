package pe.edu.upeu.service;

import pe.edu.upeu.model.Cliente;
import pe.edu.upeu.repository.ClienteRepository;
import pe.edu.upeu.repository.ClienteRepositoryImpl;
import java.util.List;

public class ClienteServiceImpl {
    private final ClienteRepository repository = new ClienteRepositoryImpl();

    public List<Cliente> listarClientes() {
        return repository.listarClientes();
    }

    public void guardarCliente(Cliente cliente) {
        repository.guardarCliente(cliente);
    }

    public void modificarCliente(Cliente cliente) {
        repository.modificarCliente(cliente);
    }

    public void eliminarCliente(int idCliente) {
        repository.eliminarCliente(idCliente);
    }
}