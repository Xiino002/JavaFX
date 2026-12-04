package cl.corredora.propiedades.repository;

import cl.corredora.propiedades.model.Propiedad;

import java.util.List;
import java.util.Optional;

/** Capa de acceso a datos orientada al dominio; la usa el controlador. */
public interface PropiedadRepository {

    Propiedad guardar(Propiedad propiedad);

    Propiedad actualizar(Propiedad propiedad);

    void eliminarPorId(Long id);

    Optional<Propiedad> buscarPorId(Long id);

    List<Propiedad> listarTodas();
}
