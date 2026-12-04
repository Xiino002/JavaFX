package cl.corredora.propiedades.repository;

import cl.corredora.propiedades.dao.PropiedadDAO;
import cl.corredora.propiedades.exception.PropiedadException;
import cl.corredora.propiedades.model.Propiedad;
import cl.corredora.propiedades.util.Validaciones;

import java.util.List;
import java.util.Optional;

public class PropiedadRepositoryImpl implements PropiedadRepository {

    private final PropiedadDAO dao;

    public PropiedadRepositoryImpl(PropiedadDAO dao) {
        this.dao = Validaciones.requerido(dao, "DAO");
    }

    @Override
    public Propiedad guardar(Propiedad propiedad) {
        Validaciones.requerido(propiedad, "Propiedad");
        if (propiedad.getId() != null) {
            throw new PropiedadException("Una propiedad nueva no debe tener ID asignado.");
        }
        return dao.insertar(propiedad);
    }

    @Override
    public Propiedad actualizar(Propiedad propiedad) {
        Validaciones.requerido(propiedad, "Propiedad");
        Long id = Validaciones.requerido(propiedad.getId(), "ID");
        if (!dao.actualizar(propiedad)) {
            throw new PropiedadException("No existe una propiedad con ID " + id + ".");
        }
        return propiedad;
    }

    @Override
    public void eliminarPorId(Long id) {
        Validaciones.requerido(id, "ID");
        if (!dao.eliminar(id)) {
            throw new PropiedadException("No existe una propiedad con ID " + id + ".");
        }
    }

    @Override
    public Optional<Propiedad> buscarPorId(Long id) {
        Validaciones.requerido(id, "ID");
        return dao.buscarPorId(id);
    }

    @Override
    public List<Propiedad> listarTodas() {
        return dao.listarTodas();
    }
}
