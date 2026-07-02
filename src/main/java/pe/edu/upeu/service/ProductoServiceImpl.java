package pe.edu.upeu.service;

import pe.edu.upeu.model.Producto;
import pe.edu.upeu.repository.ProductoRepository;
import pe.edu.upeu.repository.ProductoRepositoryImpl;

import java.util.List;

public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository repository = new ProductoRepositoryImpl();

    @Override
    public List<Producto> listarProductos() {
        return repository.listarProductos();
    }

    @Override
    public void guardarProducto(Producto producto) {
        repository.guardarProducto(producto);
    }

    @Override
    public void modificarProducto(Producto producto) {
        repository.modificarProducto(producto);
    }

    @Override
    public void eliminarProducto(int idProducto) {
        repository.eliminarProducto(idProducto);
    }
}