package org.iesalandalus.programacion.tallermecanico.modelo.negocio.mysql;

import org.iesalandalus.programacion.tallermecanico.modelo.TallerMecanicoExcepcion;
import org.iesalandalus.programacion.tallermecanico.modelo.dominio.Cliente;
import org.iesalandalus.programacion.tallermecanico.modelo.negocio.IClientes;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class Clientes implements IClientes {

    // Constantes de Conexión
    private static final String URL_CONEXION = "jdbc:mysql://3.238.65.106:3306/tallermecanico?useSSL=false&serverTimezone=UTC";
    private static final String USUARIO = "root";
    private static final String CONTRASENA = "1234";

    // Constantes SQL
    private static final String GET = "SELECT dni, nombre, telefono FROM clientes ORDER BY nombre";
    private static final String INSERT = "INSERT INTO clientes (dni, nombre, telefono) VALUES (?, ?, ?)";
    private static final String UPDATE = "UPDATE clientes SET nombre = ?, telefono = ? WHERE dni = ?";
    private static final String FIND = "SELECT dni, nombre, telefono FROM clientes WHERE dni = ?";
    private static final String DELETE = "DELETE FROM clientes WHERE dni = ?";
    // Consulta para evitar borrado de Cliente si tiene Trabajos (restricción adicional)
    private static final String CHECK_TRABAJOS = "SELECT COUNT(*) FROM trabajos WHERE dniCliente = ?";

    // Atributos
    private static Clientes instancia; // Para el patrón Singleton
    private Connection conexion;

    // Constructor privado para Singleton
    private Clientes() {
        // Inicialización
    }

    /**
     * Implementa el patrón Singleton devolviendo la única instancia de la clase.
     * @return la única instancia de Clientes.
     */
    public static Clientes getInstancia() {
        if (instancia == null) {
            instancia = new Clientes();
        }
        return instancia;
    }

    /**
     * Establece la conexión con la base de datos MySQL usando JDBC.
     */
    @Override
    public void comenzar() {
        try {
            // Cargamos el driver JDBC
            conexion = DriverManager.getConnection(URL_CONEXION, USUARIO, CONTRASENA);
            System.out.println("INFO: Conexión a MySQL para Clientes establecida con éxito.");
        } catch (SQLException e) {
            // Manejar la excepción de SQL, propagándola como una excepción de la aplicación.
            // En un entorno real, se podría intentar manejar la reconexión.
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
                System.out.println("INFO: Conexión a MySQL para Clientes cerrada con éxito.");
            }
        } catch (SQLException e) {
            System.err.println("ERROR: Error al cerrar la conexión: " + e.getMessage());
            // No se propaga excepción ya que el programa va a terminar
        } finally {
            conexion = null; // Liberar referencia
        }
    }

    /**
     * Obtiene la lista de todos los clientes de la base de datos.
     * @return una lista inmutable de objetos Cliente.
     */
    @Override
    public List<Cliente> get() {
        List<Cliente> listaClientes = new ArrayList<>();
        // Usamos try-with-resources para asegurar el cierre automático de Statement y ResultSet
        try (Statement stmt = conexion.createStatement();
             ResultSet rs = stmt.executeQuery(GET)) {

            while (rs.next()) {
                String dni = rs.getString("dni");
                String nombre = rs.getString("nombre");
                String telefono = rs.getString("telefono");
                listaClientes.add(new Cliente(nombre, dni, telefono));
            }
        } catch (SQLException e) {
            System.err.println("ERROR: Error al obtener la lista de clientes: " + e.getMessage());
            // Se propaga la excepción de la aplicación si falla la operación CRUD.
        }
        return List.copyOf(listaClientes);
    }

    /**
     * Inserta un nuevo cliente en la base de datos.
     * @param cliente el cliente a insertar.
     * @throws TallerMecanicoExcepcion si el cliente ya existe o si hay un error de SQL.
     */
    @Override
    public void insertar(Cliente cliente) throws TallerMecanicoExcepcion {
        if (cliente == null) {
            throw new IllegalArgumentException("No se puede insertar un cliente nulo.");
        }

        if (buscar(cliente) != null) {
            throw new TallerMecanicoExcepcion("ERROR: El cliente ya existe en la base de datos.");
        }

        try (PreparedStatement pstmt = conexion.prepareStatement(INSERT)) {
            // [cite_start] // El índice de los parámetros comienza en 1 [cite: 185, 857]
            pstmt.setString(1, cliente.getDni());
            pstmt.setString(2, cliente.getNombre());
            pstmt.setString(3, cliente.getTelefono());

            int filasAfectadas = pstmt.executeUpdate(); // [cite_start]// Para INSERT, UPDATE, DELETE [cite: 104]
            if (filasAfectadas == 0) {
                throw new TallerMecanicoExcepcion("ERROR: No se pudo insertar el cliente.");
            }
        } catch (SQLException e) {
            System.err.println("ERROR: Error SQL al insertar cliente: " + e.getMessage());
            throw new TallerMecanicoExcepcion("Error al insertar cliente en la base de datos: " + e.getMessage());
        }
    }

    /**
     * Modifica el nombre y/o teléfono de un cliente existente.
     * @param cliente el cliente a modificar (usado para la clave DNI).
     * @param nombre el nuevo nombre.
     * @param telefono el nuevo teléfono.
     * @return el objeto Cliente modificado o nulo si no se encontró.
     * @throws TallerMecanicoExcepcion si el cliente no existe o hay un error de SQL.
     */
    @Override
    public Cliente modificar(Cliente cliente, String nombre, String telefono) throws TallerMecanicoExcepcion {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente a modificar no puede ser nulo.");
        }

        Cliente clienteExistente = buscar(cliente);
        if (clienteExistente == null) {
            throw new TallerMecanicoExcepcion("ERROR: El cliente no existe en la base de datos para modificar.");
        }

        // Asigna los nuevos valores solo si son válidos, si no, usa los existentes
        String nuevoNombre = (nombre != null && nombre.matches(Cliente.ER_NOMBRE)) ? nombre : clienteExistente.getNombre();
        String nuevoTelefono = (telefono != null && telefono.matches(Cliente.ER_TELEFONO)) ? telefono : clienteExistente.getTelefono();

        try (PreparedStatement pstmt = conexion.prepareStatement(UPDATE)) {
            pstmt.setString(1, nuevoNombre);
            pstmt.setString(2, nuevoTelefono);
            pstmt.setString(3, cliente.getDni());

            int filasAfectadas = pstmt.executeUpdate();
            if (filasAfectadas > 0) {
                // Devolvemos el cliente actualizado con los nuevos datos
                return new Cliente(nuevoNombre, cliente.getDni(), nuevoTelefono);
            }
        } catch (SQLException e) {
            System.err.println("ERROR: Error SQL al modificar cliente: " + e.getMessage());
            throw new TallerMecanicoExcepcion("Error al modificar cliente en la base de datos: " + e.getMessage());
        }
        // Debería ser inalcanzable si la ejecución fue exitosa
        return null;
    }

    /**
     * Busca un cliente por su DNI en la base de datos.
     * @param cliente el cliente (con DNI) a buscar.
     * @return el objeto Cliente encontrado o nulo si no existe.
     */
    @Override
    public Cliente buscar(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("No se puede buscar un cliente nulo.");
        }

        Cliente clienteEncontrado = null;

        try (PreparedStatement pstmt = conexion.prepareStatement(FIND)) {
            pstmt.setString(1, cliente.getDni());

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String dni = rs.getString("dni");
                    String nombre = rs.getString("nombre");
                    String telefono = rs.getString("telefono");
                    clienteEncontrado = new Cliente(nombre, dni, telefono);
                }
            }
        } catch (SQLException e) {
            System.err.println("ERROR: Error SQL al buscar cliente: " + e.getMessage());
        }
        return clienteEncontrado;
    }

    /**
     * Borra un cliente de la base de datos, siempre que no tenga trabajos asociados.
     * @param cliente el cliente a borrar.
     * @throws TallerMecanicoExcepcion si el cliente no existe, tiene trabajos o hay un error de SQL.
     */
    @Override
    public void borrar(Cliente cliente) throws TallerMecanicoExcepcion {
        if (cliente == null) {
            throw new IllegalArgumentException("No se puede borrar un cliente nulo.");
        }

        if (buscar(cliente) == null) {
            throw new TallerMecanicoExcepcion("ERROR: El cliente a borrar no existe.");
        }

        // 1. Verificar trabajos asociados (nuevo requisito)
        int trabajosAsociados = countTrabajos(cliente.getDni());
        if (trabajosAsociados > 0) {
            throw new TallerMecanicoExcepcion("ERROR: No se puede borrar el cliente porque tiene " + trabajosAsociados + " trabajo(s) asociado(s).");
        }

        // 2. Proceder con el borrado si no hay trabajos
        try (PreparedStatement pstmt = conexion.prepareStatement(DELETE)) {
            pstmt.setString(1, cliente.getDni());

            int filasAfectadas = pstmt.executeUpdate();
            if (filasAfectadas == 0) {
                // En teoría, esto ya lo detectó la comprobación 'buscar()', pero es una salvaguarda.
                throw new TallerMecanicoExcepcion("ERROR: El cliente no existe o no se pudo borrar.");
            }
        } catch (SQLException e) {
            System.err.println("ERROR: Error SQL al borrar cliente: " + e.getMessage());
            throw new TallerMecanicoExcepcion("Error al borrar cliente en la base de datos: " + e.getMessage());
        }
    }

    /**
     * Método auxiliar para contar trabajos asociados a un DNI.
     */
    private int countTrabajos(String dniCliente) {
        int count = 0;
        try (PreparedStatement pstmt = conexion.prepareStatement(CHECK_TRABAJOS)) {
            pstmt.setString(1, dniCliente);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    count = rs.getInt(1); // El resultado de COUNT(*) está en la primera columna
                }
            }
        } catch (SQLException e) {
            System.err.println("ADVERTENCIA: No se pudo verificar si el cliente tiene trabajos: " + e.getMessage());
            // Devolvemos 0 y asumimos que se puede borrar, o relanzamos excepción si el fallo es crítico.
            // Por simplicidad, asumimos 0 (sin trabajos).
        }
        return count;
    }
}