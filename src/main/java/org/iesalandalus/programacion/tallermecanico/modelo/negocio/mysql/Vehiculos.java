package org.iesalandalus.programacion.tallermecanico.modelo.negocio.mysql;

import org.iesalandalus.programacion.tallermecanico.modelo.TallerMecanicoExcepcion;
import org.iesalandalus.programacion.tallermecanico.modelo.dominio.Vehiculo;
import org.iesalandalus.programacion.tallermecanico.modelo.negocio.IVehiculos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class Vehiculos implements IVehiculos {

    // Constantes de Conexión
    private static final String URL_CONEXION = "jdbc:mysql://3.238.65.106:3306/tallermecanico?useSSL=false&serverTimezone=UTC";
    private static final String USUARIO = "root";
    private static final String CONTRASENA = "1234";

    // Constantes SQL
    private static final String GET = "SELECT matricula, marca, modelo FROM vehiculos ORDER BY matricula";
    private static final String INSERT = "INSERT INTO vehiculos (matricula, marca, modelo) VALUES (?, ?, ?)";
    private static final String FIND = "SELECT matricula, marca, modelo FROM vehiculos WHERE matricula = ?";
    private static final String DELETE = "DELETE FROM vehiculos WHERE matricula = ?";
    // Consulta para evitar borrado de Vehiculo si tiene Trabajos (restricción adicional)
    private static final String CHECK_TRABAJOS = "SELECT COUNT(*) FROM trabajos WHERE matriculaVehiculo = ?";

    // Atributos
    private static Vehiculos instancia; // Para el patrón Singleton
    private Connection conexion;

    private Vehiculos() {}


    public static Vehiculos getInstancia() {
        if (instancia == null) {
            instancia = new Vehiculos();
        }
        return instancia;
    }


    @Override
    public void comenzar() {
        try {
            conexion = DriverManager.getConnection(URL_CONEXION, USUARIO, CONTRASENA);
            System.out.println("INFO: Conexión a MySQL para Vehiculos establecida con éxito.");
        } catch (SQLException e) {
            System.err.println("ERROR: No se pudo establecer la conexión a la base de datos.");
        }
    }

     // Cierra la conexión activa con la base de datos.
    @Override
    public void terminar() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
                System.out.println("INFO: Conexión a MySQL para Vehiculos cerrada con éxito.");
            }
        } catch (SQLException e) {
            System.err.println("ERROR: Error al cerrar la conexión: " + e.getMessage());
        } finally {
            conexion = null;
        }
    }

     // Obtiene la lista de todos los vehículos de la base de datos.

    @Override
    public List<Vehiculo> get() {
        List<Vehiculo> listaVehiculos = new ArrayList<>();
        try (Statement stmt = conexion.createStatement();
             ResultSet rs = stmt.executeQuery(GET)) {

            while (rs.next()) {
                String matricula = rs.getString("matricula");
                String marca = rs.getString("marca");
                String modelo = rs.getString("modelo");
                listaVehiculos.add(new Vehiculo(marca, modelo, matricula));
            }
        } catch (SQLException e) {
            System.err.println("ERROR: Error al obtener la lista de vehículos: " + e.getMessage());
        }
        return List.copyOf(listaVehiculos);
    }

     // Inserta un nuevo vehículo en la base de datos.
    @Override
    public void insertar(Vehiculo vehiculo) throws TallerMecanicoExcepcion {
        if (vehiculo == null) {
            throw new IllegalArgumentException("No se puede insertar un vehículo nulo.");
        }

        if (buscar(vehiculo) != null) {
            throw new TallerMecanicoExcepcion("ERROR: El vehículo ya existe en la base de datos.");
        }

        try (PreparedStatement pstmt = conexion.prepareStatement(INSERT)) {
            pstmt.setString(1, vehiculo.matricula());
            pstmt.setString(2, vehiculo.marca());
            pstmt.setString(3, vehiculo.modelo());

            int filasAfectadas = pstmt.executeUpdate();
            if (filasAfectadas == 0) {
                throw new TallerMecanicoExcepcion("ERROR: No se pudo insertar el vehículo.");
            }
        } catch (SQLException e) {
            System.err.println("ERROR: Error SQL al insertar vehículo: " + e.getMessage());
            throw new TallerMecanicoExcepcion("Error al insertar vehículo en la base de datos: " + e.getMessage());
        }
    }

     // Busca un vehículo por su matrícula en la base de datos.

    @Override
    public Vehiculo buscar(Vehiculo vehiculo) {
        if (vehiculo == null) {
            throw new IllegalArgumentException("No se puede buscar un vehículo nulo.");
        }

        Vehiculo vehiculoEncontrado = null;

        try (PreparedStatement pstmt = conexion.prepareStatement(FIND)) {
            pstmt.setString(1, vehiculo.matricula());

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String matricula = rs.getString("matricula");
                    String marca = rs.getString("marca");
                    String modelo = rs.getString("modelo");
                    vehiculoEncontrado = new Vehiculo(marca, modelo, matricula);
                }
            }
        } catch (SQLException e) {
            System.err.println("ERROR: Error SQL al buscar vehículo: " + e.getMessage());
        }
        return vehiculoEncontrado;
    }


    @Override
    public void borrar(Vehiculo vehiculo) throws TallerMecanicoExcepcion {
        if (vehiculo == null) {
            throw new IllegalArgumentException("No se puede borrar un vehículo nulo.");
        }

        if (buscar(vehiculo) == null) {
            throw new TallerMecanicoExcepcion("ERROR: El vehículo a borrar no existe.");
        }

        // 1. Verificar trabajos asociados (nuevo requisito)
        int trabajosAsociados = countTrabajos(vehiculo.matricula());
        if (trabajosAsociados > 0) {
            throw new TallerMecanicoExcepcion("ERROR: No se puede borrar el vehículo porque tiene " + trabajosAsociados + " trabajo(s) asociado(s).");
        }

        // 2. Proceder con el borrado si no hay trabajos
        try (PreparedStatement pstmt = conexion.prepareStatement(DELETE)) {
            pstmt.setString(1, vehiculo.matricula());

            int filasAfectadas = pstmt.executeUpdate();
            if (filasAfectadas == 0) {
                throw new TallerMecanicoExcepcion("ERROR: El vehículo no existe o no se pudo borrar.");
            }
        } catch (SQLException e) {
            System.err.println("ERROR: Error SQL al borrar vehículo: " + e.getMessage());
            throw new TallerMecanicoExcepcion("Error al borrar vehículo en la base de datos: " + e.getMessage());
        }
    }

    /**
     * Método auxiliar para contar trabajos asociados a una matrícula.
     */
    private int countTrabajos(String matriculaVehiculo) {
        int count = 0;
        try (PreparedStatement pstmt = conexion.prepareStatement(CHECK_TRABAJOS)) {
            pstmt.setString(1, matriculaVehiculo);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    count = rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("ADVERTENCIA: No se pudo verificar si el vehículo tiene trabajos: " + e.getMessage());
        }
        return count;
    }
}