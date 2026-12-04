package cl.corredora.propiedades.dao;

import cl.corredora.propiedades.model.Casa;
import cl.corredora.propiedades.model.Departamento;
import cl.corredora.propiedades.model.Propiedad;
import cl.corredora.propiedades.util.Validaciones;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * Implementación del DAO que mantiene las propiedades en memoria (sin base de datos).
 * Los datos viven mientras la aplicación está abierta. Se precargan algunas propiedades
 * de ejemplo para poder probar el catálogo de inmediato.
 *
 * <p>Como la capa de servicio solo conoce la interfaz {@link PropiedadDAO}, esta clase se puede
 * reemplazar más adelante por una implementación JDBC sin modificar controlador ni repositorio.
 */
public class PropiedadDAOImpl implements PropiedadDAO {

    private final Map<Long, Propiedad> almacen = new TreeMap<>();
    private long siguienteId = 1;

    public PropiedadDAOImpl() {
        cargarDatosDeEjemplo();
    }

    @Override
    public synchronized Propiedad insertar(Propiedad propiedad) {
        Validaciones.requerido(propiedad, "Propiedad");
        propiedad.setId(siguienteId++);
        almacen.put(propiedad.getId(), propiedad);
        return propiedad;
    }

    @Override
    public synchronized boolean actualizar(Propiedad propiedad) {
        Validaciones.requerido(propiedad, "Propiedad");
        Long id = propiedad.getId();
        if (id == null || !almacen.containsKey(id)) {
            return false;
        }
        almacen.put(id, propiedad);
        return true;
    }

    @Override
    public synchronized boolean eliminar(Long id) {
        return id != null && almacen.remove(id) != null;
    }

    @Override
    public synchronized Optional<Propiedad> buscarPorId(Long id) {
        return Optional.ofNullable(id == null ? null : almacen.get(id));
    }

    @Override
    public synchronized List<Propiedad> listarTodas() {
        return new ArrayList<>(almacen.values());
    }

    private void cargarDatosDeEjemplo() {
        insertar(new Casa(null, false, "Casa familiar de 4 dormitorios en Ñuñoa", 2024, 7500.00, true, "Aislada"));
        insertar(new Casa(null, true, "Casa pareada con patio en La Florida", 2010, 5200.50, true, "Pareada"));
        insertar(new Casa(null, false, "Casa continua cerca del metro en San Miguel", 1995, 4300.00, false, "Continua"));
        insertar(new Departamento(null, true, "Departamento 2D/2B amoblado en Providencia", 2025, 4800.00, true, "Norte"));
        insertar(new Departamento(null, false, "Departamento 1D/1B luminoso en Santiago Centro", 2008, 2650.75, false, "Poniente"));
        insertar(new Departamento(null, false, "Departamento 3D/2B con vista despejada en Las Condes", 2021, 9100.00, true, "Oriente"));
    }
}
