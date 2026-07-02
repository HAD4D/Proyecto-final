package pe.edu.upeu.config;

import javafx.scene.Scene;
import java.util.ArrayList;
import java.util.List;

public class ThemeManager {
    private static boolean modoOscuro = true; // Iniciamos en modo oscuro (Estilo Gamer)
    private static final List<Scene> escenasRegistradas = new ArrayList<>();

    public static void registrarEscena(Scene scene) {
        escenasRegistradas.add(scene);
        aplicarTemaAEscena(scene);
    }

    public static void alternarTema() {
        modoOscuro = !modoOscuro; // Corrección: Ahora sí invierte el estado lógico
        for (Scene scene : escenasRegistradas) {
            aplicarTemaAEscena(scene);
        }
    }

    public static boolean isModoOscuro() {
        return modoOscuro;
    }

    private static void aplicarTemaAEscena(Scene scene) {
        scene.getStylesheets().clear();
        if (modoOscuro) {
            scene.getStylesheets().add(ThemeManager.class.getResource("/css/estilo-oscuro.css").toExternalForm());
        } else {
            scene.getStylesheets().add(ThemeManager.class.getResource("/css/estilo-azul.css").toExternalForm());
        }
    }
}