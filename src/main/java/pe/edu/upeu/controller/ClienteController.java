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
import pe.edu.upeu.model.Cliente;
import pe.edu.upeu.repository.ClienteRepository;
import pe.edu.upeu.repository.ClienteRepositoryImpl;

import java.net.URL;
import java.util.ResourceBundle;

public class ClienteController implements Initializable {
    @FXML private TextField txtDocumento, txtNombres, txtTelefono, txtCorreo;
    @FXML private Button btnRegistrar;
    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Cliente, Integer> colId;
    @FXML private TableColumn<Cliente, String> colDocumento, colNombres, colTelefono, colCorreo;

    private final ClienteRepository repository = new ClienteRepositoryImpl();
    private ObservableList<Cliente> listaObservable = FXCollections.observableArrayList();
    private Cliente clienteEnEdicion = null;

    // Estilo CSS para el borde rojo de error
    private final String ESTILO_ERROR = "-fx-border-color: #ef4444; -fx-border-width: 1.5px; -fx-border-radius: 6px;";

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(new PropertyValueFactory<>("idCliente"));
        colDocumento.setCellValueFactory(new PropertyValueFactory<>("documento"));
        colNombres.setCellValueFactory(new PropertyValueFactory<>("nombres"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));
        listar();

        // Restaurar placeholders originales al hacer clic
        configurarRestauracionFoco(txtDocumento, "Número de DNI o RUC");
        configurarRestauracionFoco(txtNombres, "Nombres y Apellidos completos");
        configurarRestauracionFoco(txtTelefono, "Ej: 987654321");
        configurarRestauracionFoco(txtCorreo, "Ej: cliente@correo.com");
    }

    private void listar() {
        listaObservable.clear();
        listaObservable.addAll(repository.listarClientes());
        tablaClientes.setItems(listaObservable);
        tablaClientes.refresh();
    }

    @FXML
    void registrar(ActionEvent event) {
        // Limpiar estilos previos
        txtDocumento.setStyle("");
        txtNombres.setStyle("");
        txtTelefono.setStyle("");
        txtCorreo.setStyle("");

        boolean error = false;
        String documento = txtDocumento.getText() == null ? "" : txtDocumento.getText().trim();
        String nombres = txtNombres.getText() == null ? "" : txtNombres.getText().trim();
        String telefono = txtTelefono.getText() == null ? "" : txtTelefono.getText().trim();
        String correo = txtCorreo.getText() == null ? "" : txtCorreo.getText().trim();

        // 1. VALIDACIÓN: TODOS LOS CAMPOS SON OBLIGATORIOS (Si uno está vacío, marca error)
        if (documento.isEmpty()) {
            txtDocumento.setStyle(ESTILO_ERROR);
            txtDocumento.setPromptText("* Este campo es obligatorio");
            error = true;
        }
        if (nombres.isEmpty()) {
            txtNombres.setStyle(ESTILO_ERROR);
            txtNombres.setPromptText("* Este campo es obligatorio");
            error = true;
        }
        if (telefono.isEmpty()) {
            txtTelefono.setStyle(ESTILO_ERROR);
            txtTelefono.setPromptText("* Este campo es obligatorio");
            error = true;
        }
        if (correo.isEmpty()) {
            txtCorreo.setStyle(ESTILO_ERROR);
            txtCorreo.setPromptText("* Este campo es obligatorio");
            error = true;
        }

        // Si hay campos vacíos, frena inmediatamente aquí
        if (error) return;

        // 2. VALIDACIÓN DE FORMATO: DOCUMENTO (DNI suele tener 8 dígitos, RUC 11)
        if (!documento.matches("\\d{8}|\\d{11}")) {
            txtDocumento.clear();
            txtDocumento.setStyle(ESTILO_ERROR);
            txtDocumento.setPromptText("* Debe tener 8 o 11 dígitos");
            error = true;
        }

        // 3. VALIDACIÓN DE FORMATO: TELÉFONO (Solo números de 7 a 11 dígitos)
        if (!telefono.matches("\\d+") || telefono.length() < 7 || telefono.length() > 11) {
            txtTelefono.clear();
            txtTelefono.setStyle(ESTILO_ERROR);
            txtTelefono.setPromptText("* Teléfono inválido (Solo números)");
            error = true;
        }

        // 4. VALIDACIÓN DE FORMATO: CORREO ELECTRÓNICO ELECTRÓNICO (Estructura estricta)
        // Evita que pase texto plano como "pepito"
        String regexEmail = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$";
        if (!correo.matches(regexEmail)) {
            txtCorreo.clear();
            txtCorreo.setStyle(ESTILO_ERROR);
            txtCorreo.setPromptText("* Correo inválido (ejemplo@dominio.com)");
            error = true;
        }

        // 🛑 CONTROL DE DETENCIÓN: Si falló algún formato, no continúa
        if (error) return;

        // 5. VALIDACIÓN DE DUPLICADOS EN BASE DE DATOS
        if (clienteEnEdicion == null || !clienteEnEdicion.getDocumento().equals(documento)) {
            boolean yaExiste = listaObservable.stream()
                    .anyMatch(c -> c.getDocumento().equalsIgnoreCase(documento));

            if (yaExiste) {
                txtDocumento.clear();
                txtDocumento.setStyle(ESTILO_ERROR);
                txtDocumento.setPromptText("* El documento ya está registrado");
                return;
            }
        }

        // Guardar o Modificar en SQLite
        if (clienteEnEdicion == null) {
            Cliente c = new Cliente();
            c.setDocumento(documento);
            c.setNombres(nombres);
            c.setTelefono(telefono);
            c.setCorreo(correo);
            repository.guardarCliente(c);
        } else {
            clienteEnEdicion.setDocumento(documento);
            clienteEnEdicion.setNombres(nombres);
            clienteEnEdicion.setTelefono(telefono);
            clienteEnEdicion.setCorreo(correo);
            repository.modificarCliente(clienteEnEdicion);
        }
        listar();
        limpiar(null);
    }

    @FXML
    void prepararEdicion(ActionEvent event) {
        clienteEnEdicion = tablaClientes.getSelectionModel().getSelectedItem();
        if (clienteEnEdicion == null) return;

        limpiarEstilosError();
        txtDocumento.setText(clienteEnEdicion.getDocumento());
        txtNombres.setText(clienteEnEdicion.getNombres());
        txtTelefono.setText(clienteEnEdicion.getTelefono());
        txtCorreo.setText(clienteEnEdicion.getCorreo());
        btnRegistrar.setText("ACTUALIZAR");
        btnRegistrar.setStyle("-fx-background-color: #eab308; -fx-text-fill: #121214; -fx-font-weight: bold;");
    }

    @FXML
    void eliminarSeleccionado(ActionEvent event) {
        Cliente c = tablaClientes.getSelectionModel().getSelectedItem();
        if (c == null) return;

        repository.eliminarCliente(c.getIdCliente());
        listar();
        limpiar(null);
    }

    @FXML
    void limpiar(ActionEvent event) {
        txtDocumento.clear();
        txtNombres.clear();
        txtTelefono.clear();
        txtCorreo.clear();
        limpiarEstilosError();
        clienteEnEdicion = null;
        btnRegistrar.setText("Registrar");
        btnRegistrar.setStyle("");
        if (!btnRegistrar.getStyleClass().contains("button-primary")) {
            btnRegistrar.getStyleClass().add("button-primary");
        }
        txtDocumento.requestFocus();
    }

    private void limpiarEstilosError() {
        txtDocumento.setStyle("");
        txtNombres.setStyle("");
        txtTelefono.setStyle("");
        txtCorreo.setStyle("");

        txtDocumento.setPromptText("Número de DNI o RUC");
        txtNombres.setPromptText("Nombres y Apellidos completos");
        txtTelefono.setPromptText("Ej: 987654321");
        txtCorreo.setPromptText("Ej: cliente@correo.com");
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