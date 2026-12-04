package cl.corredora.propiedades;

/**
 * Punto de entrada para ejecutar desde el IDE (botón Run de IntelliJ) o con "java -cp".
 *
 * No extiende {@link javafx.application.Application} a propósito: cuando la clase
 * principal sí lo hace, la JVM exige JavaFX en el module-path y falla con
 * "JavaFX runtime components are missing". Delegando en MainApp, JavaFX se carga
 * desde el classpath que arma Maven.
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        MainApp.main(args);
    }
}
