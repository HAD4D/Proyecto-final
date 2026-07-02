package pe.edu.upeu.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import pe.edu.upeu.config.ThemeManager;

public class LoginController {
    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtClave;

    @FXML
    void login(ActionEvent event) {
        String usuario = txtUsuario.getText().trim();
        String clave = txtClave.getText().trim();

        if (usuario.isEmpty() || clave.isEmpty()) {
            mostrarAlerta("Campos Vacíos", "Por favor, completa los campos.", AlertType.WARNING);
            return;
        }

        if (usuario.equals("admin") && clave.equals("123456")) {
            try {
                Stage stageActual = (Stage) ((Node) event.getSource()).getScene().getWindow();
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/main.fxml"));
                Parent root = loader.load();

                Scene nuevaEscena = new Scene(root, 800, 550);
                // Vinculamos la ventana principal al sistema de temas
                ThemeManager.registrarEscena(nuevaEscena);

                stageActual.setScene(nuevaEscena);
                stageActual.setTitle("SysVentas Tecno - Panel de Control");
                stageActual.centerOnScreen();
                stageActual.show();
            } catch (Exception e) {
                e.printStackTrace();
                mostrarAlerta("Error", "No se pudo cargar el menú: " + e.getMessage(), AlertType.ERROR);
            }
        } else {
            mostrarAlerta("Error de Login", "Credenciales incorrectas.", AlertType.ERROR);
        }
    }

    @FXML
    void cerrar(ActionEvent event) {
        System.exit(0);
    }

    private void mostrarAlerta(String titulo, String mensaje, AlertType tipo) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}