package pe.edu.upeu.repository;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import pe.edu.upeu.config.ConnS;
import pe.edu.upeu.model.Producto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ProductoRepositoryImpl implements ProductoRepository {
    private Connection connection;

    public ProductoRepositoryImpl() {
        this.connection = ConnS.getInstance().getConnection();
    }

    @Override
    public List<Producto> listarProductos() {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT * FROM producto";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Producto p = new Producto();
                p.setIdProducto(rs.getInt("id_producto"));
                p.setNombre(rs.getString("nombre"));
                p.setPrecio(rs.getDouble("precio"));
                p.setStock(rs.getInt("stock"));
                p.setIdMarca(rs.getInt("id_marca"));
                p.setIdCategoria(rs.getInt("id_categoria"));
                lista.add(p);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lista;
    }

    @Override
    public void guardarProducto(Producto producto) {
        String sql = "INSERT INTO producto (nombre, precio, stock, id_marca, id_categoria) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, producto.getNombre());
            ps.setDouble(2, producto.getPrecio());
            ps.setInt(3, producto.getStock());
            ps.setInt(4, 1); // Apunta a la marca ID 1 que acabamos de crear en DBeaver
            ps.setInt(5, 1); // Apunta a la categoría ID 1 que acabamos de crear en DBeaver
            ps.executeUpdate();
            System.out.println("=> ÉXITO: ¡Producto insertado en SQLite correctamente!");
        } catch (Exception e) {
            System.err.println("=> ERROR AL GUARDAR EN SQLITE: " + e.getMessage());
            e.printStackTrace();
            // Esto saltará en tu pantalla de Java si la base de datos rechaza el producto
            javafx.application.Platform.runLater(() -> {
                Alert alerta = new Alert(AlertType.ERROR);
                alerta.setTitle("Error Crítico de Base de Datos");
                alerta.setHeaderText("No se pudo guardar en SQLite");
                alerta.setContentText(e.getMessage());
                alerta.showAndWait();
            });
        }
    }

    @Override
    public void modificarProducto(Producto producto) {
        String sql = "UPDATE producto SET nombre=?, precio=?, stock=? WHERE id_producto=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, producto.getNombre());
            ps.setDouble(2, producto.getPrecio());
            ps.setInt(3, producto.getStock());
            ps.setInt(4, producto.getIdProducto());
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void eliminarProducto(int idProducto) {
        String sql = "DELETE FROM producto WHERE id_producto=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idProducto);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}