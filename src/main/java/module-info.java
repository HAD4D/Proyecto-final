module pe.edu.upeu {
    // Módulos obligatorios de JavaFX
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    // Módulo nativo para los servicios de impresión (javax.print)
    requires java.desktop;

    // Módulos para persistencia y base de datos
    requires java.sql;
    requires com.zaxxer.hikari;
    requires org.xerial.sqlitejdbc;

    // Módulo de Lombok
    requires static lombok;

    // 🚀 CORRECCIÓN: Usamos el nombre modular que corresponde al iText de tu pom.xml
    requires itext;

    // Exportamos los paquetes raíz para el motor de JavaFX
    exports pe.edu.upeu;
    exports pe.edu.upeu.controller;
    exports pe.edu.upeu.model;

    // Abrimos los paquetes de forma reflexiva para FXML y TableViews
    opens pe.edu.upeu to javafx.fxml, javafx.graphics;
    opens pe.edu.upeu.controller to javafx.fxml;
    opens pe.edu.upeu.model to javafx.base;
}