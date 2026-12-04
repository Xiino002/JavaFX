package cl.corredora.propiedades.model;

import cl.corredora.propiedades.util.Validaciones;

import java.util.List;

public class Casa extends Propiedad {

    public static final List<String> TIPOS_VALIDOS = List.of("Pareada", "Aislada", "Continua");

    private Boolean tieneJardin;
    private String tipoCasa;

    public Casa(Long id, Boolean amoblada, String descripcion, int anioConstruccion,
                Double valorUF, Boolean tieneJardin, String tipoCasa) {
        super(id, amoblada, descripcion, anioConstruccion, valorUF);
        setTieneJardin(tieneJardin);
        setTipoCasa(tipoCasa);
    }

    @Override
    public String getTipo() {
        return "Casa";
    }

    public Boolean getTieneJardin() {
        return tieneJardin;
    }

    public final void setTieneJardin(Boolean tieneJardin) {
        this.tieneJardin = Validaciones.requerido(tieneJardin, "Tiene jardín");
    }

    public String getTipoCasa() {
        return tipoCasa;
    }

    public final void setTipoCasa(String tipoCasa) {
        this.tipoCasa = Validaciones.opcionValida(tipoCasa, TIPOS_VALIDOS, "Tipo de casa");
    }
}
