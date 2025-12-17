package com.pj.sijdb.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * @author Marco Moreno
 */
public final class AccesoDB {

    // Para que no se pueda crear instancias de esta clase
    private AccesoDB() {
    }

    // Retorna un objeto de tipo Connection
    public static Connection getConnectionPostgreSQL() throws SQLException {
        Connection cn = null;
        try {
            Class.forName("org.postgresql.Driver").newInstance();
            String url = "jdbc:postgresql://192.168.177.102:5432/SIJ";
            cn = DriverManager.getConnection(url, "usuariobd", "contra");
        } catch (SQLException e) {
            System.out.println("\ne -> " + e);

        } catch (Exception e) {
            System.out.println("\ne -> " + e);
            System.out.println("\n No se pudo establecer conexion con la base de Datos");
        }
        return cn;
    }

    // Retorna un objeto de tipo Connection
    public static Connection getConnectionSybase() throws SQLException {
        Connection cn = null;
        try {
            Class.forName("com.sybase.jdbc4.jdbc.SybDriver").newInstance();
            String url = "jdbc:sybase:Tds:172.17.72.73:2811/sij11_001_25_01";
            cn = DriverManager.getConnection(url, "usuariosij", "contraseniaponer");
        } catch (SQLException e) {
            System.out.println("\ne -> " + e);

        } catch (Exception e) {
            System.out.println("\ne -> " + e);
            System.out.println("\n No se pudo establecer conexion con la base de Datos");
        }
        return cn;
    }
}
