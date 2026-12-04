package cl.corredora.propiedades.controller;

import cl.corredora.propiedades.exception.PropiedadException;
import cl.corredora.propiedades.model.Casa;
import cl.corredora.propiedades.model.Departamento;
import cl.corredora.propiedades.model.Propiedad;
import cl.corredora.propiedades.repository.PropiedadRepository;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    private static final String TIPO_CASA = "Casa";
    private static final String TIPO_DEPARTAMENTO = "Departamento";
    private static final String TODAS = "Todas";
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    private final PropiedadRepository repository;

    private final ObservableList<Propiedad> propiedades = FXCollections.observableArrayList();
    private final FilteredList<Propiedad> propiedadesFiltradas = new FilteredList<>(propiedades, p -> true);
    private final SortedList<Propiedad> propiedadesOrdenadas = new SortedList<>(propiedadesFiltradas);

    // --- Tabla ---
    @FXML private TableView<Propiedad> tablaPropiedades;
    @FXML private TableColumn<Propiedad, Long> colId;
    @FXML private TableColumn<Propiedad, String> colTipo;
    @FXML private TableColumn<Propiedad, String> colAmoblada;
    @FXML private TableColumn<Propiedad, String> colDescripcion;
    @FXML private TableColumn<Propiedad, Integer> colAnio;
    @FXML private TableColumn<Propiedad, Double> colValor;
    @FXML private TableColumn<Propiedad, String> colDetalle;
    @FXML private TableColumn<Propiedad, String> colCondicion;

    // --- Formulario ---
    @FXML private ComboBox<String> cmbTipoPropiedad;
    @FXML private CheckBox chkAmoblada;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtAnio;
    @FXML private TextField txtValorUF;
    @FXML private VBox panelCasa;
    @FXML private CheckBox chkJardin;
    @FXML private ComboBox<String> cmbTipoCasa;
    @FXML private VBox panelDepartamento;
    @FXML private CheckBox chkEstacionamiento;
    @FXML private ComboBox<String> cmbOrientacion;
    @FXML private Button btnCrear;
    @FXML private Button btnActualizar;
    @FXML private Button btnEliminar;
    @FXML private Button btnLimpiar;
    @FXML private TextField txtBuscarId;
    @FXML private Label lblIdSeleccionado;

    // --- Funcionalidad extra: filtros dinámicos ---
    @FXML private ComboBox<String> cmbFiltroCondicion;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private Label lblResultados;

    public MainController(PropiedadRepository repository) {
        this.repository = repository;
    }

    @FXML
    private void initialize() {
        configurarCombos();
        configurarPaneles();
        configurarTabla();
        configurarFiltros();
        configurarBotones();
        cargarPropiedades();
    }

    // ------------------------------------------------------------------
    // Configuración inicial
    // ------------------------------------------------------------------

    private void configurarCombos() {
        cmbTipoPropiedad.setItems(FXCollections.observableArrayList(TIPO_CASA, TIPO_DEPARTAMENTO));
        cmbTipoPropiedad.setValue(TIPO_CASA);
        cmbTipoCasa.setItems(FXCollections.observableArrayList(Casa.TIPOS_VALIDOS));
        cmbOrientacion.setItems(FXCollections.observableArrayList(Departamento.ORIENTACIONES_VALIDAS));
    }

    private void configurarPaneles() {
        panelCasa.visibleProperty().bind(cmbTipoPropiedad.valueProperty().isEqualTo(TIPO_CASA));
        panelCasa.managedProperty().bind(panelCasa.visibleProperty());
        panelDepartamento.visibleProperty().bind(cmbTipoPropiedad.valueProperty().isEqualTo(TIPO_DEPARTAMENTO));
        panelDepartamento.managedProperty().bind(panelDepartamento.visibleProperty());
    }

    private void configurarTabla() {
        colId.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getId()));
        colTipo.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getTipo()));
        colAmoblada.setCellValueFactory(c -> new ReadOnlyStringWrapper(siNo(c.getValue().getAmoblada())));
        colDescripcion.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getDescripcion()));
        colAnio.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getAnioConstruccion()));
        colValor.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getValorUF()));
        colDetalle.setCellValueFactory(c -> new ReadOnlyStringWrapper(describirDetalle(c.getValue())));
        colCondicion.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getCondicion()));

        colValor.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double valor, boolean vacio) {
                super.updateItem(valor, vacio);
                setText(vacio || valor == null ? null : String.format(LOCALE_CL, "%,.2f", valor));
            }
        });

        propiedadesOrdenadas.comparatorProperty().bind(tablaPropiedades.comparatorProperty());
        tablaPropiedades.setItems(propiedadesOrdenadas);

        tablaPropiedades.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nueva) -> {
            if (nueva != null) {
                cargarEnFormulario(nueva);
            } else {
                prepararModoCreacion();
            }
        });
    }

    private void configurarFiltros() {
        cmbFiltroCondicion.setItems(FXCollections.observableArrayList(TODAS, "Nuevas", "Usadas"));
        cmbFiltroCondicion.setValue(TODAS);
        cmbFiltroTipo.setItems(FXCollections.observableArrayList(TODAS, "Casas", "Departamentos"));
        cmbFiltroTipo.setValue(TODAS);

        cmbFiltroCondicion.valueProperty().addListener((obs, a, b) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((obs, a, b) -> aplicarFiltros());
    }

    private void configurarBotones() {
        var sinSeleccion = tablaPropiedades.getSelectionModel().selectedItemProperty().isNull();
        btnActualizar.disableProperty().bind(sinSeleccion);
        btnEliminar.disableProperty().bind(sinSeleccion);
    }

    // ------------------------------------------------------------------
    // Filtros dinámicos (FilteredList, sin tocar la DB)
    // ------------------------------------------------------------------

    private void aplicarFiltros() {
        String condicion = cmbFiltroCondicion.getValue();
        String tipo = cmbFiltroTipo.getValue();
        propiedadesFiltradas.setPredicate(p -> coincideCondicion(p, condicion) && coincideTipo(p, tipo));
        actualizarContador();
    }

    private boolean coincideCondicion(Propiedad p, String filtro) {
        if (filtro == null || TODAS.equals(filtro)) {
            return true;
        }
        return "Nuevas".equals(filtro) ? "Nueva".equals(p.getCondicion()) : "Usada".equals(p.getCondicion());
    }

    private boolean coincideTipo(Propiedad p, String filtro) {
        if (filtro == null || TODAS.equals(filtro)) {
            return true;
        }
        return "Casas".equals(filtro) ? p instanceof Casa : p instanceof Departamento;
    }

    private void actualizarContador() {
        lblResultados.setText("Mostrando " + propiedadesFiltradas.size() + " de " + propiedades.size() + " propiedades");
    }

    // ------------------------------------------------------------------
    // Acciones de la vista
    // ------------------------------------------------------------------

    @FXML
    private void onCrear() {
        if (!formularioValido()) {
            return;
        }
        try {
            Propiedad nueva = construirDesdeFormulario(null);
            Propiedad guardada = repository.guardar(nueva);
            cargarPropiedades();
            limpiarFormulario();
            mostrar(AlertType.INFORMATION, "Propiedad creada",
                    "La propiedad se registró con el ID " + guardada.getId() + ".");
        } catch (PropiedadException e) {
            mostrar(AlertType.ERROR, "No se pudo crear la propiedad", e.getMessage());
        }
    }

    @FXML
    private void onActualizar() {
        Propiedad seleccionada = tablaPropiedades.getSelectionModel().getSelectedItem();
        if (seleccionada == null || !formularioValido()) {
            return;
        }
        if (!confirmar("Confirmar actualización",
                "¿Desea guardar los cambios de la propiedad con ID " + seleccionada.getId() + "?")) {
            return;
        }
        try {
            Propiedad modificada = construirDesdeFormulario(seleccionada.getId());
            repository.actualizar(modificada);
            cargarPropiedades();
            limpiarFormulario();
            mostrar(AlertType.INFORMATION, "Propiedad actualizada",
                    "Los cambios de la propiedad " + modificada.getId() + " fueron guardados.");
        } catch (PropiedadException e) {
            mostrar(AlertType.ERROR, "No se pudo actualizar la propiedad", e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Propiedad seleccionada = tablaPropiedades.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            return;
        }
        if (!confirmar("Confirmar eliminación",
                "¿Está seguro de eliminar la propiedad con ID " + seleccionada.getId() + "? Esta acción no se puede deshacer.")) {
            return;
        }
        try {
            repository.eliminarPorId(seleccionada.getId());
            cargarPropiedades();
            limpiarFormulario();
            mostrar(AlertType.INFORMATION, "Propiedad eliminada",
                    "La propiedad " + seleccionada.getId() + " fue eliminada.");
        } catch (PropiedadException e) {
            mostrar(AlertType.ERROR, "No se pudo eliminar la propiedad", e.getMessage());
        }
    }

    @FXML
    private void onLimpiar() {
        limpiarFormulario();
    }

    @FXML
    private void onBuscarPorId() {
        String texto = txtBuscarId.getText() == null ? "" : txtBuscarId.getText().trim();
        Long id;
        try {
            id = Long.parseLong(texto);
            if (id <= 0) {
                throw new NumberFormatException("ID no positivo");
            }
        } catch (NumberFormatException e) {
            mostrar(AlertType.WARNING, "ID inválido", "Ingrese un ID numérico mayor que 0.");
            return;
        }

        try {
            Optional<Propiedad> encontrada = repository.buscarPorId(id);
            if (encontrada.isEmpty()) {
                mostrar(AlertType.INFORMATION, "Sin resultados", "No existe una propiedad con ID " + id + ".");
                return;
            }
            cmbFiltroCondicion.setValue(TODAS);
            cmbFiltroTipo.setValue(TODAS);
            cargarPropiedades();
            propiedadesOrdenadas.stream()
                    .filter(p -> id.equals(p.getId()))
                    .findFirst()
                    .ifPresentOrElse(p -> {
                        tablaPropiedades.getSelectionModel().select(p);
                        tablaPropiedades.scrollTo(p);
                    }, () -> cargarEnFormulario(encontrada.get()));
        } catch (PropiedadException e) {
            mostrar(AlertType.ERROR, "Error en la búsqueda", e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // Carga de datos y manejo del formulario
    // ------------------------------------------------------------------

    private void cargarPropiedades() {
        try {
            propiedades.setAll(repository.listarTodas());
        } catch (PropiedadException e) {
            mostrar(AlertType.ERROR, "No se pudo cargar el catálogo", e.getMessage());
        }
        actualizarContador();
    }

    private void cargarEnFormulario(Propiedad p) {
        chkAmoblada.setSelected(p.getAmoblada());
        txtDescripcion.setText(p.getDescripcion());
        txtAnio.setText(String.valueOf(p.getAnioConstruccion()));
        txtValorUF.setText(BigDecimal.valueOf(p.getValorUF()).toPlainString());

        if (p instanceof Casa casa) {
            cmbTipoPropiedad.setValue(TIPO_CASA);
            chkJardin.setSelected(casa.getTieneJardin());
            cmbTipoCasa.setValue(casa.getTipoCasa());
        } else if (p instanceof Departamento depto) {
            cmbTipoPropiedad.setValue(TIPO_DEPARTAMENTO);
            chkEstacionamiento.setSelected(depto.getTieneEstacionamiento());
            cmbOrientacion.setValue(depto.getOrientacion());
        }
        cmbTipoPropiedad.setDisable(true);
        lblIdSeleccionado.setText("ID seleccionado: " + p.getId());
    }

    private void limpiarFormulario() {
        tablaPropiedades.getSelectionModel().clearSelection();
        chkAmoblada.setSelected(false);
        txtDescripcion.clear();
        txtAnio.clear();
        txtValorUF.clear();
        chkJardin.setSelected(false);
        cmbTipoCasa.setValue(null);
        chkEstacionamiento.setSelected(false);
        cmbOrientacion.setValue(null);
        txtBuscarId.clear();
        cmbTipoPropiedad.setValue(TIPO_CASA);
        prepararModoCreacion();
    }

    private void prepararModoCreacion() {
        cmbTipoPropiedad.setDisable(false);
        lblIdSeleccionado.setText("ID seleccionado: —");
    }

    // ------------------------------------------------------------------
    // Validación (primera capa: formulario) y construcción del modelo
    // (segunda capa: setters del modelo)
    // ------------------------------------------------------------------

    private boolean formularioValido() {
        List<String> errores = new ArrayList<>();

        String tipo = cmbTipoPropiedad.getValue();
        if (tipo == null) {
            errores.add("Seleccione el tipo de propiedad.");
        }

        String descripcion = txtDescripcion.getText() == null ? "" : txtDescripcion.getText().trim();
        if (descripcion.isEmpty()) {
            errores.add("La descripción es obligatoria.");
        } else if (descripcion.length() > Propiedad.DESCRIPCION_MAXIMA) {
            errores.add("La descripción no puede superar los " + Propiedad.DESCRIPCION_MAXIMA + " caracteres.");
        }

        try {
            int anio = Integer.parseInt(txtAnio.getText() == null ? "" : txtAnio.getText().trim());
            if (anio < Propiedad.ANIO_MINIMO || anio > Propiedad.anioActual()) {
                errores.add("El año de construcción debe estar entre " + Propiedad.ANIO_MINIMO
                        + " y " + Propiedad.anioActual() + ".");
            }
        } catch (NumberFormatException e) {
            errores.add("El año de construcción debe ser un número entero.");
        }

        try {
            double valor = parsearValorUF();
            if (Double.isNaN(valor) || Double.isInfinite(valor) || valor <= 0 || valor > Propiedad.VALOR_UF_MAXIMO) {
                errores.add("El valor en UF debe ser mayor que 0 y no superar " + (long) Propiedad.VALOR_UF_MAXIMO + ".");
            }
        } catch (NumberFormatException e) {
            errores.add("El valor en UF debe ser un número válido (ej: 3500.50).");
        }

        if (TIPO_CASA.equals(tipo) && !Casa.TIPOS_VALIDOS.contains(cmbTipoCasa.getValue())) {
            errores.add("Seleccione un tipo de casa válido (" + String.join(", ", Casa.TIPOS_VALIDOS) + ").");
        }
        if (TIPO_DEPARTAMENTO.equals(tipo) && !Departamento.ORIENTACIONES_VALIDAS.contains(cmbOrientacion.getValue())) {
            errores.add("Seleccione una orientación válida (" + String.join(", ", Departamento.ORIENTACIONES_VALIDAS) + ").");
        }

        if (!errores.isEmpty()) {
            mostrar(AlertType.WARNING, "Datos del formulario inválidos", "• " + String.join("\n• ", errores));
            return false;
        }
        return true;
    }

    private double parsearValorUF() {
        String texto = txtValorUF.getText() == null ? "" : txtValorUF.getText().trim().replace(',', '.');
        return Double.parseDouble(texto);
    }

    private Propiedad construirDesdeFormulario(Long id) {
        boolean amoblada = chkAmoblada.isSelected();
        String descripcion = txtDescripcion.getText();
        int anio = Integer.parseInt(txtAnio.getText().trim());
        double valorUF = parsearValorUF();

        return switch (cmbTipoPropiedad.getValue()) {
            case TIPO_CASA -> new Casa(id, amoblada, descripcion, anio, valorUF,
                    chkJardin.isSelected(), cmbTipoCasa.getValue());
            case TIPO_DEPARTAMENTO -> new Departamento(id, amoblada, descripcion, anio, valorUF,
                    chkEstacionamiento.isSelected(), cmbOrientacion.getValue());
            default -> throw new PropiedadException("Tipo de propiedad no soportado.");
        };
    }

    // ------------------------------------------------------------------
    // Utilidades de presentación
    // ------------------------------------------------------------------

    private String describirDetalle(Propiedad p) {
        if (p instanceof Casa casa) {
            return "Jardín: " + siNo(casa.getTieneJardin()) + " | " + casa.getTipoCasa();
        }
        if (p instanceof Departamento depto) {
            return "Estac.: " + siNo(depto.getTieneEstacionamiento()) + " | " + depto.getOrientacion();
        }
        return "";
    }

    private String siNo(Boolean valor) {
        return Boolean.TRUE.equals(valor) ? "Sí" : "No";
    }

    private void mostrar(AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private boolean confirmar(String titulo, String mensaje) {
        ButtonType confirmar = new ButtonType("Confirmar", ButtonData.OK_DONE);
        ButtonType cancelar = new ButtonType("Cancelar", ButtonData.CANCEL_CLOSE);
        Alert alerta = new Alert(AlertType.CONFIRMATION, mensaje, confirmar, cancelar);
        alerta.setTitle(titulo);
        alerta.setHeaderText(titulo);
        return alerta.showAndWait().filter(b -> b == confirmar).isPresent();
    }
}
