package cl.corredora.propiedades.dao;

import cl.corredora.propiedades.model.Propiedad;

import java.util.List;
import java.util.Optional;

public interface PropiedadDAO {

    Propiedad insertar(Propiedad propiedad);

    boolean actualizar(Propiedad propiedad);

    boolean eliminar(Long id);

    Optional<Propiedad> buscarPorId(Long id);

    List<Propiedad> listarTodas();
}
