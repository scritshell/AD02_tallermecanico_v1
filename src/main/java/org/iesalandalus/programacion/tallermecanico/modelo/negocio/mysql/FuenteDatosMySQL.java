package org.iesalandalus.programacion.tallermecanico.modelo.negocio.mysql;

import org.iesalandalus.programacion.tallermecanico.modelo.negocio.IClientes;
import org.iesalandalus.programacion.tallermecanico.modelo.negocio.IFuenteDatos;
import org.iesalandalus.programacion.tallermecanico.modelo.negocio.ITrabajos;
import org.iesalandalus.programacion.tallermecanico.modelo.negocio.IVehiculos;


public class FuenteDatosMySQL implements IFuenteDatos {

    @Override
    public IClientes crearClientes() {
        return Clientes.getInstancia(); // Devuelve la versión MySQL
    }

    @Override
    public IVehiculos crearVehiculos() {
        return Vehiculos.getInstancia(); // Devuelve la versión MySQL
    }

    @Override
    public ITrabajos crearTrabajos() {
        return Trabajos.getInstancia(); // Devuelve la versión MySQL
    }
}