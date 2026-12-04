package cl.corredora.propiedades.model;

import cl.corredora.propiedades.exception.PropiedadException;
import cl.corredora.propiedades.util.Validaciones;

import java.time.Year;

/**
 * Superclase abstracta del catálogo. Todos los setters validan y lanzan
 * {@link PropiedadException} ante datos inválidos.
 */
public abstract class Propiedad {

    public static final int ANIO_MINIMO = 1800;
    public static final int DESCRIPCION_MAXIMA = 500;
    public static final double VALOR_UF_MAXIMO = 1_000_000d;
    public static final int ANTIGUEDAD_MAXIMA_NUEVA = 5;

    private Long id;
    private Boolean amoblada;
    private String descripcion;
    private int anioConstruccion;
    private Double valorUF;

    protected Propiedad(Long id, Boolean amoblada, String descripcion,
                        int anioConstruccion, Double valorUF) {
        setId(id);
        setAmoblada(amoblada);
        setDescripcion(descripcion);
        setAnioConstruccion(anioConstruccion);
        setValorUF(valorUF);
    }

    public static int anioActual() {
        return Year.now().getValue();
    }

    /** Campo calculado: no se persiste en la base de datos. */
    public String getCondicion() {
        return (anioActual() - anioConstruccion) <= ANTIGUEDAD_MAXIMA_NUEVA ? "Nueva" : "Usada";
    }

    /** Nombre legible del tipo concreto ("Casa" o "Departamento"). */
    public abstract String getTipo();

    public Long getId() {
        return id;
    }

    /** El ID puede ser null (propiedad aún no persistida); si existe debe ser positivo. */
    public final void setId(Long id) {
        if (id != null && id <= 0) {
            throw new PropiedadException("El ID debe ser un número positivo.");
        }
        this.id = id;
    }

    public Boolean getAmoblada() {
        return amoblada;
    }

    public final void setAmoblada(Boolean amoblada) {
        this.amoblada = Validaciones.requerido(amoblada, "Amoblada");
    }

    public String getDescripcion() {
        return descripcion;
    }

    public final void setDescripcion(String descripcion) {
        this.descripcion = Validaciones.textoObligatorio(descripcion, "Descripción", DESCRIPCION_MAXIMA);
    }

    public int getAnioConstruccion() {
        return anioConstruccion;
    }

    public final void setAnioConstruccion(int anioConstruccion) {
        this.anioConstruccion = Validaciones.enRango(
                anioConstruccion, ANIO_MINIMO, anioActual(), "Año de construcción");
    }

    public Double getValorUF() {
        return valorUF;
    }

    public final void setValorUF(Double valorUF) {
        this.valorUF = Validaciones.positivo(valorUF, "Valor UF", VALOR_UF_MAXIMO);
    }

    @Override
    public String toString() {
        return getTipo() + "[id=" + id + ", año=" + anioConstruccion + ", UF=" + valorUF + "]";
    }
}
