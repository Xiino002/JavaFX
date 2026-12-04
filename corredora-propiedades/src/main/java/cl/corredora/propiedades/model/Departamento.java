package cl.corredora.propiedades.model;

import cl.corredora.propiedades.util.Validaciones;

import java.util.List;

public class Departamento extends Propiedad {

    public static final List<String> ORIENTACIONES_VALIDAS = List.of("Norte", "Sur", "Oriente", "Poniente");

    private Boolean tieneEstacionamiento;
    private String orientacion;

    public Departamento(Long id, Boolean amoblada, String descripcion, int anioConstruccion,
                        Double valorUF, Boolean tieneEstacionamiento, String orientacion) {
        super(id, amoblada, descripcion, anioConstruccion, valorUF);
        setTieneEstacionamiento(tieneEstacionamiento);
        setOrientacion(orientacion);
    }

    @Override
    public String getTipo() {
        return "Departamento";
    }

    public Boolean getTieneEstacionamiento() {
        return tieneEstacionamiento;
    }

    public final void setTieneEstacionamiento(Boolean tieneEstacionamiento) {
        this.tieneEstacionamiento = Validaciones.requerido(tieneEstacionamiento, "Tiene estacionamiento");
    }

    public String getOrientacion() {
        return orientacion;
    }

    public final void setOrientacion(String orientacion) {
        this.orientacion = Validaciones.opcionValida(orientacion, ORIENTACIONES_VALIDAS, "Orientación");
    }
}
