package pe.edu.upeu.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import pe.edu.upeu.model.Producto;
import pe.edu.upeu.repository.ProductoRepository;
import pe.edu.upeu.repository.ProductoRepositoryImpl;

import java.net.URL;
import java.util.ResourceBundle;

public class ProductoController implements Initializable {
    @FXML private TextField txtNombre, txtPrecio, txtStock;
    @FXML private Button btnRegistrar;
    @FXML private TableView<Producto> tablaProductos;
    @FXML private TableColumn<Producto, Integer> colId;
    @FXML private TableColumn<Producto, String> colNombre;
    @FXML private TableColumn<Producto, Double> colPrecio;
    @FXML private TableColumn<Producto, Integer> colStock;

    private final ProductoRepository repository = new ProductoRepositoryImpl();
    private ObservableList<Producto> listaObservable = FXCollections.observableArrayList();
    private Producto productoEnEdicion = null;

    // Estilo CSS para el borde rojo de error
    private final String ESTILO_ERROR = "-fx-border-color: #ef4444; -fx-border-width: 1.5px; -fx-border-radius: 6px;";

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(new PropertyValueFactory<>("idProducto"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        listar();

        // Restaurar placeholders originales al enfocar
        configurarRestauracionFoco(txtNombre, "Nombre del componente");
        configurarRestauracionFoco(txtPrecio, "Precio unitario (S/.)");
        configurarRestauracionFoco(txtStock, "Cantidad inicial");
    }

    private void listar() {
        listaObservable.clear();
        listaObservable.addAll(repository.listarProductos());
        tablaProductos.setItems(listaObservable);
        tablaProductos.refresh();
    }

    @FXML
    void registrar(ActionEvent event) {
        txtNombre.setStyle("");
        txtPrecio.setStyle("");
        txtStock.setStyle("");

        boolean error = false;

        // 🚀 1. VALIDACIÓN DE CAMPOS VACÍOS EN EL CUADRO DE TEXTO
        if (txtNombre.getText().trim().isEmpty()) {
            txtNombre.setStyle(ESTILO_ERROR);
            txtNombre.setPromptText("⚠️ Nombre obligatorio");
            error = true;
        }
        if (txtPrecio.getText().trim().isEmpty()) {
            txtPrecio.setStyle(ESTILO_ERROR);
            txtPrecio.setPromptText("⚠️ Precio obligatorio");
            error = true;
        }
        if (txtStock.getText().trim().isEmpty()) {
            txtStock.setStyle(ESTILO_ERROR);
            txtStock.setPromptText("⚠️ Stock obligatorio");
            error = true;
        }

        if (error) return;

        try {
            String nombre = txtNombre.getText().trim();
            double precio = Double.parseDouble(txtPrecio.getText().trim());
            int stock = Integer.parseInt(txtStock.getText().trim());

            boolean errorLogico = false;

            // 🚀 2. ADVERTENCIAS DE FORMATO DE VALORES LÓGICOS
            if (precio <= 0) {
                txtPrecio.clear();
                txtPrecio.setStyle(ESTILO_ERROR);
                txtPrecio.setPromptText("⚠️ Debe ser > S/. 0.00");
                errorLogico = true;
            }
            if (stock < 0) {
                txtStock.clear();
                txtStock.setStyle(ESTILO_ERROR);
                txtStock.setPromptText("⚠️ No puede ser < 0");
                errorLogico = true;
            }

            if (errorLogico) return;

            if (productoEnEdicion == null) {
                Producto p = new Producto();
                p.setNombre(nombre);
                p.setPrecio(precio);
                p.setStock(stock);
                repository.guardarProducto(p);
            } else {
                productoEnEdicion.setNombre(nombre);
                productoEnEdicion.setPrecio(precio);
                productoEnEdicion.setStock(stock);
                repository.modificarProducto(productoEnEdicion);
            }
            listar();
            limpiar(null);
        } catch (NumberFormatException e) {
            // 🚀 3. ERROR SI METEN LETRAS EN CAMPOS NUMÉRICOS
            if (!esNumerico(txtPrecio.getText())) {
                txtPrecio.clear();
                txtPrecio.setStyle(ESTILO_ERROR);
                txtPrecio.setPromptText("⚠️ Ingrese un precio válido");
            }
            if (!esEntero(txtStock.getText())) {
                txtStock.clear();
                txtStock.setStyle(ESTILO_ERROR);
                txtStock.setPromptText("⚠️ Ingrese un entero válido");
            }
        }
    }

    private boolean esNumerico(String str) {
        try { Double.parseDouble(str); return true; } catch(NumberFormatException e){ return false; }
    }

    private boolean esEntero(String str) {
        try { Integer.parseInt(str); return true; } catch(NumberFormatException e){ return false; }
    }

    @FXML
    void prepararEdicion(ActionEvent event) {
        productoEnEdicion = tablaProductos.getSelectionModel().getSelectedItem();
        if (productoEnEdicion == null) return;

        limpiarEstilosError();
        txtNombre.setText(productoEnEdicion.getNombre());
        txtPrecio.setText(String.valueOf(productoEnEdicion.getPrecio()));
        txtStock.setText(String.valueOf(productoEnEdicion.getStock()));
        btnRegistrar.setText("ACTUALIZAR");
        btnRegistrar.setStyle("-fx-background-color: #eab308; -fx-text-fill: #121214; -fx-font-weight: bold;");
    }

    @FXML
    void eliminarSeleccionado(ActionEvent event) {
        Producto p = tablaProductos.getSelectionModel().getSelectedItem();
        if (p == null) return;

        repository.eliminarProducto(p.getIdProducto());
        listar();
        limpiar(null);
    }

    @FXML
    void limpiar(ActionEvent event) {
        txtNombre.clear();
        txtPrecio.clear();
        txtStock.clear();
        limpiarEstilosError();
        productoEnEdicion = null;
        btnRegistrar.setText("Guardar");
        btnRegistrar.setStyle("");
        if (!btnRegistrar.getStyleClass().contains("button-primary")) {
            btnRegistrar.getStyleClass().add("button-primary");
        }
        txtNombre.requestFocus();
    }

    private void limpiarEstilosError() {
        txtNombre.setStyle("");
        txtPrecio.setStyle("");
        txtStock.setStyle("");
        txtNombre.setPromptText("Nombre del componente");
        txtPrecio.setPromptText("Precio unitario (S/.)");
        txtStock.setPromptText("Cantidad inicial");
    }

    private void configurarRestauracionFoco(TextField campo, String textoOriginal) {
        campo.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                campo.setStyle("");
                campo.setPromptText(textoOriginal);
            }
        });
    }
}