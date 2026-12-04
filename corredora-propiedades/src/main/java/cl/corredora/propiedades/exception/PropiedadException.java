package cl.corredora.propiedades.exception;

public class PropiedadException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public PropiedadException(String mensaje) {
        super(mensaje);
    }

    public PropiedadException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
