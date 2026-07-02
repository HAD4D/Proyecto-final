package pe.edu.upeu.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.SQLException;

public class ConnS {
    private static ConnS instance;
    private HikariDataSource dataSource;

    private ConnS() {
        HikariConfig config = new HikariConfig();
        // Conexión al archivo físico local de SQLite
        config.setJdbcUrl("jdbc:sqlite:sysventas.db");
        config.setDriverClassName("org.sqlite.JDBC");

        config.setUsername("");
        config.setPassword("");

        // Ajustes de rendimiento para evitar bloqueos
        config.setMaximumPoolSize(5);
        config.setIdleTimeout(30000);
        config.setConnectionTimeout(10000);

        this.dataSource = new HikariDataSource(config);
    }

    public static synchronized ConnS getInstance() {
        if (instance == null) {
            instance = new ConnS();
        }
        return instance;
    }

    public Connection getConnection() {
        try {
            Connection conn = dataSource.getConnection();
            // Activamos soporte estricto de Foreign Keys en SQLite
            conn.createStatement().execute("PRAGMA foreign_keys = ON;");
            return conn;
        } catch (SQLException e) {
            System.err.println("Error al obtener conexión SQLite: " + e.getMessage());
            return null;
        }
    }
}