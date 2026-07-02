package pe.edu.upeu.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import pe.edu.upeu.config.ThemeManager;
import java.net.URL;
import java.util.ResourceBundle;

public class MainController implements Initializable {

    @Override
    public void initialize(URL url, ResourceBundle rb) {}

    @FXML
    void menuProductos(ActionEvent event) {
        abrirVentana("/view/productos.fxml", "Gestión de Stock Tecnológico");
    }

    @FXML
    void menuClientes(ActionEvent event) {
        abrirVentana("/view/clientes.fxml", "Mantenimiento de Clientes");
    }

    @FXML
    void menuVentas(ActionEvent event) {
        abrirVentana("/view/ventas.fxml", "Módulo de Facturación y Ventas");
    }

    @FXML
    void cambiarTema(ActionEvent event) {
        ThemeManager.alternarTema(); // Cambia de Claro a Oscuro y viceversa globalmente
    }

    private void abrirVentana(String fxmlPath, String titulo) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            Scene scene = new Scene(root);

            // Registramos la ventana flotante para que herede el diseño correcto
            ThemeManager.registrarEscena(scene);

            Stage stage = new Stage();
            stage.setScene(scene);
            stage.setTitle(titulo);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}