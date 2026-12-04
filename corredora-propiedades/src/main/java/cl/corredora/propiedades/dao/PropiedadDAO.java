package cl.corredora.propiedades.dao;

import cl.corredora.propiedades.model.Propiedad;

import java.util.List;
import java.util.Optional;

/** Acceso directo a la tabla PROPIEDAD (SQL/JDBC). */
public interface PropiedadDAO {

    /** Inserta la propiedad y asigna el ID generado por la base de datos. */
    Propiedad insertar(Propiedad propiedad);

    /** @return true si se actualizó una fila; false si el ID no existe. */
    boolean actualizar(Propiedad propiedad);

    /** @return true si se eliminó una fila; false si el ID no existe. */
    boolean eliminar(Long id);

    Optional<Propiedad> buscarPorId(Long id);

    List<Propiedad> listarTodas();
}
