package pe.edu.upeu.repository;

import pe.edu.upeu.model.Producto;
import java.util.List;

public interface ProductoRepository {
    List<Producto> listarProductos();
    void guardarProducto(Producto producto);
    void modificarProducto(Producto producto);
    void eliminarProducto(int idProducto);
}