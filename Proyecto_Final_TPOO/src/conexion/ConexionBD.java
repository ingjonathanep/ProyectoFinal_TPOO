package conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import javax.swing.JOptionPane;

public class ConexionBD {

    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String URL =
            "jdbc:mysql://localhost:3306/citas_medicas?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private static Connection conexion;

    public static Connection conectar() {
        if (conexion != null) {
            try {
                if (!conexion.isClosed()) {
                    return conexion;
                }
            } catch (SQLException e) {
                System.err.println("Error verificando la conexión activa: " + e.getMessage());
            }
        }

        try {
            Class.forName(DRIVER);
            conexion = DriverManager.getConnection(URL, USER, PASSWORD);
            return conexion;
        } catch (ClassNotFoundException e) {
            String mensaje = "No se encontró el driver JDBC de MySQL. Agrega mysql-connector-j al classpath.";
            JOptionPane.showMessageDialog(null, mensaje + "\n" + e.getMessage());
            System.err.println(mensaje);
            e.printStackTrace();
        } catch (SQLException e) {
            String mensaje = "No se pudo conectar a MySQL. Verifica servidor, puerto, usuario, contraseña y nombre de la base de datos.";
            JOptionPane.showMessageDialog(null, mensaje + "\n" + e.getMessage());
            System.err.println(mensaje);
            e.printStackTrace();
        }
        return null;
    }

    public static void cerrar(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, "Error al cerrar la conexión: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    public Connection close() {
        if (conexion != null) {
            try {
                conexion.close();
                conexion = null;
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, "Error al cerrar la conexión: " + e.getMessage());
                e.printStackTrace();
            }
        }
        return conexion;
    }
/*
    public static void main(String[] args) {
        try (Connection conn = conectar()) {
            if (conn != null) {
                System.out.println("Conexión a MySQL establecida correctamente.");
            } else {
                System.out.println("No se pudo establecer la conexión a MySQL.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }*/
}