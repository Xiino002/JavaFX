package cl.corredora.propiedades.exception;

/**
 * Excepción de dominio de la aplicación. Se usa tanto para errores de validación
 * del modelo como para fallos de persistencia y reglas de negocio.
 */
public class PropiedadException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public PropiedadException(String mensaje) {
        super(mensaje);
    }

    public PropiedadException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
