package cl.corredora.propiedades.util;

import cl.corredora.propiedades.exception.PropiedadException;

import java.util.Collection;

/**
 * Validaciones reutilizables. Lanzan {@link PropiedadException} con un mensaje
 * legible para el usuario final.
 */
public final class Validaciones {

    private Validaciones() {
    }

    public static <T> T requerido(T valor, String campo) {
        if (valor == null) {
            throw new PropiedadException("El campo '" + campo + "' es obligatorio.");
        }
        return valor;
    }

    public static String textoObligatorio(String valor, String campo, int longitudMaxima) {
        requerido(valor, campo);
        String limpio = valor.trim();
        if (limpio.isEmpty()) {
            throw new PropiedadException("El campo '" + campo + "' no puede estar vacío.");
        }
        if (limpio.length() > longitudMaxima) {
            throw new PropiedadException("El campo '" + campo + "' no puede superar los "
                    + longitudMaxima + " caracteres.");
        }
        return limpio;
    }

    public static int enRango(int valor, int minimo, int maximo, String campo) {
        if (valor < minimo || valor > maximo) {
            throw new PropiedadException("El campo '" + campo + "' debe estar entre "
                    + minimo + " y " + maximo + ".");
        }
        return valor;
    }

    public static double positivo(Double valor, String campo, double maximo) {
        requerido(valor, campo);
        if (valor.isNaN() || valor.isInfinite() || valor <= 0 || valor > maximo) {
            throw new PropiedadException("El campo '" + campo
                    + "' debe ser un número mayor que 0 y menor o igual a " + maximo + ".");
        }
        return valor;
    }

    public static String opcionValida(String valor, Collection<String> opciones, String campo) {
        requerido(valor, campo);
        if (!opciones.contains(valor)) {
            throw new PropiedadException("El valor '" + valor + "' no es válido para '" + campo
                    + "'. Opciones permitidas: " + String.join(", ", opciones) + ".");
        }
        return valor;
    }
}
