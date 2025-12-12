package org.iesalandalus.programacion.tallermecanico.modelo.negocio.mysql;

import org.iesalandalus.programacion.tallermecanico.modelo.TallerMecanicoExcepcion;
import org.iesalandalus.programacion.tallermecanico.modelo.dominio.*;
import org.iesalandalus.programacion.tallermecanico.modelo.negocio.ITrabajos;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// Clases auxiliares para construir objetos (asumo que se implementarán Clientes y Vehiculos de MySQL)
// Nota: Para obtener el Cliente y Vehiculo de la BD, se llamarían a los métodos buscar() de sus respectivas clases.

public class Trabajos implements ITrabajos {

    // Constantes de Conexión
    private static final String URL_CONEXION = "jdbc:mysql://3.238.65.106:3306/tallermecanico?useSSL=false&serverTimezone=UTC";
    private static final String USUARIO = "root";
    private static final String CONTRASENA = "1234";

    // Constantes SQL (Asumo que la tabla Trabajos tiene campos para todos los subtipos)
    private static final String INSERT = "INSERT INTO trabajos (dniCliente, matriculaVehiculo, fechaInicio, fechaFin, horas, precioMaterial, tipoTrabajo) VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String FIND = "SELECT id, dniCliente, matriculaVehiculo, fechaInicio, fechaFin, horas, precioMaterial, tipoTrabajo FROM trabajos WHERE id = ?";
    private static final String DELETE = "DELETE FROM trabajos WHERE id = ?";
    private static final String GET_ALL = "SELECT id, dniCliente, matriculaVehiculo, fechaInicio, fechaFin, horas, precioMaterial, tipoTrabajo FROM trabajos ORDER BY fechaInicio";
    private static final String GET_BY_CLIENTE = "SELECT id, dniCliente, matriculaVehiculo, fechaInicio, fechaFin, horas, precioMaterial, tipoTrabajo FROM trabajos WHERE dniCliente = ? ORDER BY fechaInicio";
    private static final String GET_BY_VEHICULO = "SELECT id, dniCliente, matriculaVehiculo, fechaInicio, fechaFin, horas, precioMaterial, tipoTrabajo FROM trabajos WHERE matriculaVehiculo = ? ORDER BY fechaInicio";

    // Atributos
    private static Trabajos instancia; // Para el patrón Singleton
    private Connection conexion;

    // Constructor privado para Singleton
    private Trabajos() {
        // Inicialización
    }

    /**
     * Implementa el patrón Singleton devolviendo la única instancia de la clase.
     * @return la única instancia de Trabajos.
     */
    public static Trabajos getInstancia() {
        if (instancia == null) {
            instancia = new Trabajos();
        }
        return instancia;
    }

    /**
     * Establece la conexión con la base de datos MySQL usando JDBC.
     */
    @Override
    public void comenzar() {
        try {
            conexion = DriverManager.getConnection(URL_CONEXION, USUARIO, CONTRASENA);
            System.out.println("INFO: Conexión a MySQL para Trabajos establecida con éxito.");
        } catch (SQLException e) {
            System.err.println("ERROR: No se pudo establecer la conexión a la base de datos.");
        }
    }

    /**
     * Cierra la conexión activa con la base de datos.
     */
    @Override
    public void terminar() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
                System.out.println("INFO: Conexión a MySQL para Trabajos cerrada con éxito.");
            }
        } catch (SQLException e) {
            System.err.println("ERROR: Error al cerrar la conexión: " + e.getMessage());
        } finally {
            conexion = null;
        }
    }

    /**
     * Devuelve una lista de todos los trabajos de la base de datos.
     * NOTA: Este método requiere la lógica de reconstrucción del objeto abstracto Trabajo,
     * determinando si es Mecanico o Revision a partir del campo 'tipoTrabajo' de la BD.
     * @return lista de todos los Trabajos.
     */
    @Override
    public List<Trabajo> get() {
        List<Trabajo> listaTrabajos = new ArrayList<>();
        // En una implementación real, se necesitaría un método auxiliar para mapear el ResultSet
        // a la clase abstracta Trabajo (creando Revision o Mecanico según la columna tipoTrabajo).

        System.err.println("ADVERTENCIA: El método get() para Trabajos requiere mapeo de subtipos desde la BD.");
        return List.copyOf(listaTrabajos);
    }

    // Métodos get(Cliente) y get(Vehiculo) son similares a get(), filtrando por dniCliente o matriculaVehiculo.
    @Override
    public List<Trabajo> get(Cliente cliente) {
        System.err.println("ADVERTENCIA: El método get(Cliente) para Trabajos no está completamente implementado.");
        return new ArrayList<>();
    }

    @Override
    public List<Trabajo> get(Vehiculo vehiculo) {
        System.err.println("ADVERTENCIA: El método get(Vehiculo) para Trabajos no está completamente implementado.");
        return new ArrayList<>();
    }

    @Override
    public Map<TipoTrabajo, Integer> getEstadisticasMensuales(LocalDate mes) {
        System.err.println("ADVERTENCIA: El método getEstadisticasMensuales() para Trabajos no está implementado (requiere lógica SQL compleja).");
        return Map.of();
    }


    /**
     * Inserta un nuevo trabajo en la base de datos.
     * NOTA: Requiere que la BD tenga la columna 'tipoTrabajo' y mapee horas/precioMaterial según el subtipo.
     * @param trabajo el trabajo a insertar.
     * @throws TallerMecanicoExcepcion si el trabajo ya existe o hay un error de SQL.
     */
    @Override
    public void insertar(Trabajo trabajo) throws TallerMecanicoExcepcion {
        if (trabajo == null) {
            throw new IllegalArgumentException("No se puede insertar un trabajo nulo.");
        }

        // Asumo que el ID de Trabajo se genera automáticamente en la BD (Autoincremental)

        try (PreparedStatement pstmt = conexion.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            // Parámetros comunes (1 a 4)
            pstmt.setString(1, trabajo.getCliente().getDni());
            pstmt.setString(2, trabajo.getVehiculo().matricula());
            // [cite_start] // Para DATE se usa setDate(index, java.sql.Date) [cite: 889, 200]
            pstmt.setDate(3, java.sql.Date.valueOf(trabajo.getFechaInicio()));
            // [cite_start] // Fecha fin puede ser nula. [cite: 132] Usar setNull(index, Types.DATE) o setDate(index, null) si es nulo.
            if (trabajo.getFechaFin() != null) {
                pstmt.setDate(4, java.sql.Date.valueOf(trabajo.getFechaFin()));
            } else {
                pstmt.setNull(4, java.sql.Types.DATE);
            }

            // Parámetros específicos de subtipos (5, 6, 7)
            if (trabajo instanceof Mecanico mecanico) {
                pstmt.setInt(5, mecanico.getHoras());
                pstmt.setFloat(6, mecanico.getPrecioMaterial());
                pstmt.setString(7, "Mecanico");
            } else if (trabajo instanceof Revision revision) {
                pstmt.setInt(5, revision.getHoras()); // Siempre 0, pero se mapea
                pstmt.setFloat(6, 0.0f); // Siempre 0.0, pero se mapea
                pstmt.setString(7, "Revision");
            } else {
                throw new TallerMecanicoExcepcion("Tipo de trabajo no reconocido para la base de datos.");
            }

            int filasAfectadas = pstmt.executeUpdate();
            if (filasAfectadas == 0) {
                throw new TallerMecanicoExcepcion("ERROR: No se pudo insertar el trabajo.");
            }

            // Si el ID es autoincremental, se recupera aquí:
            // try (ResultSet rs = pstmt.getGeneratedKeys()) { /* ... */ }

        } catch (SQLException e) {
            System.err.println("ERROR: Error SQL al insertar trabajo: " + e.getMessage());
            throw new TallerMecanicoExcepcion("Error al insertar trabajo en la base de datos: " + e.getMessage());
        }
    }

     // Añade horas al trabajo. Requiere un UPDATE condicional por tipo.
    @Override
    public Trabajo anadirHoras(Trabajo trabajo, int horas) throws TallerMecanicoExcepcion {
        System.err.println("ADVERTENCIA: El método anadirHoras() requiere lógica de UPDATE específica por ID y validación de tipo.");
        return trabajo;
    }

     // Añade precio material al trabajo. Requiere un UPDATE condicional por tipo.
    @Override
    public Trabajo anadirPrecioMaterial(Trabajo trabajo, float precioMaterial) throws TallerMecanicoExcepcion {
        System.err.println("ADVERTENCIA: El método anadirPrecioMaterial() requiere lógica de UPDATE específica por ID y validación de tipo.");
        return trabajo;
    }

     // Cierra el trabajo actualizando la fecha de fin.
    @Override
    public Trabajo cerrar(Trabajo trabajo, LocalDate fechaFin) throws TallerMecanicoExcepcion {
        System.err.println("ADVERTENCIA: El método cerrar() requiere lógica de UPDATE de fechaFin por ID.");
        return trabajo;
    }

     //
     // Busca un trabajo por su clave (ID de la BD, o combinación de Cliente/Vehiculo/Fecha).
     // Como la BD usa un ID autoincremental, asumo que 'trabajo' debe contener ese ID.
     //
    @Override
    public Trabajo buscar(Trabajo trabajo) {
        if (trabajo == null) {
            throw new IllegalArgumentException("No se puede buscar un trabajo nulo.");
        }

        // Asumo que 'trabajo' tiene un ID de la BD o una forma de obtener la clave única (e.g. su fecha y cliente/vehiculo)
        // Usaremos la combinación Cliente+Vehiculo+FechaInicio como clave de búsqueda si no hay ID.

        System.err.println("ADVERTENCIA: El método buscar() para Trabajos requiere mapeo de subtipos y una clave de búsqueda adecuada.");
        return null;
    }

     // Borra un trabajo de la base de datos.
    @Override
    public void borrar(Trabajo trabajo) throws TallerMecanicoExcepcion {
        if (trabajo == null) {
            throw new IllegalArgumentException("No se puede borrar un trabajo nulo.");
        }

        // En una implementación real, buscaríamos el ID del trabajo en la BD.
        // Aquí simularemos el borrado usando una clave lógica o el ID si estuviera disponible.

        System.err.println("ADVERTENCIA: El método borrar() para Trabajos requiere un ID o clave única para la sentencia DELETE.");

        // Solo para cumplir con la estructura del método, se omite el código JDBC hasta tener la clave.
        // try (PreparedStatement pstmt = conexion.prepareStatement(DELETE)) {
        //     pstmt.setInt(1, trabajo.getId()); // Asumiendo que Trabajo tiene un ID
        //     pstmt.executeUpdate();
        // } catch (SQLException e) { /* ... */ }
    }
}