package com.example.examen_dao;

import com.example.examen_dao.dao.CitaDAO;
import com.example.examen_dao.dao.ClientaDAO;
import com.example.examen_dao.dao.EstadoCitaDAO;
import com.example.examen_dao.dao.TipoServicioDAO;
import com.example.examen_dao.model.Cita;
import com.example.examen_dao.model.Clienta;
import com.example.examen_dao.model.EstadoCita;
import com.example.examen_dao.model.TipoServicio;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

public class HelloController {

    // --- Campos pestaña Gestión de Citas ---
    @FXML private TextField txtCodigoCita;
    @FXML private ComboBox<Clienta> cmbClienta;
    @FXML private ComboBox<TipoServicio> cmbServicio;
    @FXML private ComboBox<EstadoCita> cmbEstado;
    @FXML private DatePicker dpFecha;
    @FXML private ComboBox<String> cmbHora;
    @FXML private TextField txtDecoracion;
    @FXML private TextField txtDescuento;
    @FXML private TextField txtTotal;
    @FXML private TextField txtAbono;
    @FXML private TextField txtSaldo;
    @FXML private TextArea txtObservaciones;

    @FXML private Button btnGuardar;
    @FXML private Button btnActualizar;
    @FXML private Button btnEliminar;
    @FXML private Button btnLimpiar;

    // --- Búsqueda y tabla de citas ---
    @FXML private TextField txtBuscarCita;
    @FXML private TableView<Cita> tblCitas;
    @FXML private TableColumn<Cita, String> colCodigo;
    @FXML private TableColumn<Cita, String> colClienta;
    @FXML private TableColumn<Cita, String> colServicio;
    @FXML private TableColumn<Cita, String> colFechaHora;
    @FXML private TableColumn<Cita, String> colEstado;
    @FXML private TableColumn<Cita, Double> colTotal;
    @FXML private TableColumn<Cita, Double> colAbono;
    @FXML private TableColumn<Cita, Double> colSaldo;

    // --- Campos pestaña Clientas ---
    @FXML private TextField txtCodigoClienta;
    @FXML private TextField txtNombreClienta;
    @FXML private TextField txtTelefonoClienta;
    @FXML private TextField txtCorreoClienta;

    @FXML private TableView<Clienta> tblClientas;
    @FXML private TableColumn<Clienta, String> colCliCodigo;
    @FXML private TableColumn<Clienta, String> colCliNombre;
    @FXML private TableColumn<Clienta, String> colCliTelefono;
    @FXML private TableColumn<Clienta, String> colCliCorreo;

    // --- DAOs y listas observables ---
    private final ClientaDAO clientaDAO = new ClientaDAO();
    private final TipoServicioDAO tipoServicioDAO = new TipoServicioDAO();
    private final EstadoCitaDAO estadoCitaDAO = new EstadoCitaDAO();
    private final CitaDAO citaDAO = new CitaDAO();

    private final ObservableList<Cita> listaCitas = FXCollections.observableArrayList();
    private final ObservableList<Clienta> listaClientas = FXCollections.observableArrayList();
    private Cita citaSeleccionada;

    private static final List<String> BLOQUES_HORARIOS = Arrays.asList(
            "09:00", "10:30", "12:00", "14:00", "15:30", "17:00", "18:30"
    );
    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    @FXML
    public void initialize() {
        configurarCombos();
        configurarTablas();
        configurarCalculosAutomaticos();
        configurarFiltroBusqueda();
        configurarSeleccionTabla();
        cargarDatosIniciales();
    }

    private void configurarCombos() {
        cmbClienta.setConverter(new StringConverter<>() {
            @Override
            public String toString(Clienta c) {
                return c == null ? "" : c.getNombreCompleto();
            }
            @Override
            public Clienta fromString(String s) {
                return null;
            }
        });

        cmbServicio.setConverter(new StringConverter<>() {
            @Override
            public String toString(TipoServicio ts) {
                return ts == null ? "" : ts.getNombreServicio() + " ($" + (int) ts.getPrecioBase() + ")";
            }
            @Override
            public TipoServicio fromString(String s) {
                return null;
            }
        });

        cmbEstado.setConverter(new StringConverter<>() {
            @Override
            public String toString(EstadoCita ec) {
                return ec == null ? "" : ec.getNombreEstado();
            }
            @Override
            public EstadoCita fromString(String s) {
                return null;
            }
        });

        dpFecha.valueProperty().addListener((obs, oldDate, newDate) -> actualizarHorasDisponibles(newDate, null));
    }

    private void configurarTablas() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigoCita()));
        colClienta.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombreClienta()));
        colServicio.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombreServicio()));
        colFechaHora.setCellValueFactory(d -> {
            LocalDateTime fh = d.getValue().getFechaHora();
            return new SimpleStringProperty(fh != null ? fh.format(FORMATO_FECHA_HORA) : "");
        });
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombreEstado()));
        colTotal.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().getValorTotal()).asObject());
        colAbono.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().getAbono()).asObject());
        colSaldo.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().getSaldoPendiente()).asObject());

        colCliCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigoClienta()));
        colCliNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombreCompleto()));
        colCliTelefono.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTelefono()));
        colCliCorreo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCorreo()));

        tblClientas.setItems(listaClientas);
    }

    private void configurarCalculosAutomaticos() {
        cmbServicio.valueProperty().addListener((obs, o, n) -> recalcularMontos());
        txtDecoracion.textProperty().addListener((obs, o, n) -> recalcularMontos());
        txtDescuento.textProperty().addListener((obs, o, n) -> recalcularMontos());
        txtAbono.textProperty().addListener((obs, o, n) -> recalcularMontos());
    }

    private void recalcularMontos() {
        double base = cmbServicio.getValue() != null ? cmbServicio.getValue().getPrecioBase() : 0.0;
        double decoracion = parsearDecimalSeguro(txtDecoracion.getText());
        double descuentoPct = parsearDecimalSeguro(txtDescuento.getText());
        double abono = parsearDecimalSeguro(txtAbono.getText());

        double subtotal = Math.max(0.0, base + decoracion);
        double montoDescuento = subtotal * (descuentoPct / 100.0);
        double total = Math.max(0.0, subtotal - montoDescuento);
        double saldo = Math.max(0.0, total - abono);

        txtTotal.setText(String.format("%.0f", total));
        txtSaldo.setText(String.format("%.0f", saldo));
    }

    private double parsearDecimalSeguro(String texto) {
        if (texto == null || texto.isBlank()) {
            return 0.0;
        }
        try {
            return Math.max(0.0, Double.parseDouble(texto.trim().replace(",", ".")));
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private void configurarFiltroBusqueda() {
        FilteredList<Cita> filtradas = new FilteredList<>(listaCitas, p -> true);
        txtBuscarCita.textProperty().addListener((obs, oldVal, newVal) -> {
            String filtro = newVal == null ? "" : newVal.trim().toLowerCase();
            filtradas.setPredicate(cita -> {
                if (filtro.isEmpty()) {
                    return true;
                }
                String codigo = cita.getCodigoCita() != null ? cita.getCodigoCita().toLowerCase() : "";
                String clienta = cita.getNombreClienta() != null ? cita.getNombreClienta().toLowerCase() : "";
                String servicio = cita.getNombreServicio() != null ? cita.getNombreServicio().toLowerCase() : "";
                return codigo.contains(filtro) || clienta.contains(filtro) || servicio.contains(filtro);
            });
        });
        tblCitas.setItems(filtradas);
    }

    private void configurarSeleccionTabla() {
        tblCitas.getSelectionModel().selectedItemProperty().addListener((obs, oldCita, nuevaCita) -> {
            if (nuevaCita != null) {
                cargarCitaEnFormulario(nuevaCita);
            }
        });
    }

    @FXML
    public void cargarDatosIniciales() {
        try {
            List<Clienta> clientas = clientaDAO.listarTodas();
            listaClientas.setAll(clientas);
            cmbClienta.setItems(FXCollections.observableArrayList(clientas));

            List<TipoServicio> servicios = tipoServicioDAO.listarTodos();
            cmbServicio.setItems(FXCollections.observableArrayList(servicios));

            List<EstadoCita> estados = estadoCitaDAO.listarTodos();
            cmbEstado.setItems(FXCollections.observableArrayList(estados));
            if (!estados.isEmpty() && cmbEstado.getValue() == null) {
                cmbEstado.getSelectionModel().selectFirst();
            }

            listaCitas.setAll(citaDAO.listarTodas());
            recalcularMontos();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", "No se pudieron cargar los datos: " + e.getMessage());
        }
    }

    private void actualizarHorasDisponibles(LocalDate fecha, String horaActualPermitida) {
        cmbHora.getItems().clear();
        if (fecha == null) {
            return;
        }
        try {
            List<String> ocupadas = citaDAO.obtenerHorasOcupadasPorFecha(fecha);
            for (String bloque : BLOQUES_HORARIOS) {
                if (!ocupadas.contains(bloque) || bloque.equals(horaActualPermitida)) {
                    cmbHora.getItems().add(bloque);
                }
            }
            if (horaActualPermitida != null && cmbHora.getItems().contains(horaActualPermitida)) {
                cmbHora.setValue(horaActualPermitida);
            } else if (!cmbHora.getItems().isEmpty()) {
                cmbHora.getSelectionModel().selectFirst();
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al consultar horarios", e.getMessage());
        }
    }

    private void cargarCitaEnFormulario(Cita cita) {
        citaSeleccionada = cita;
        txtCodigoCita.setText(cita.getCodigoCita());
        txtDecoracion.setText(String.format("%.0f", cita.getValorDecoracion()));
        txtDescuento.setText(String.format("%.0f", cita.getDescuentoAplicado()));
        txtAbono.setText(String.format("%.0f", cita.getAbono()));
        txtObservaciones.setText(cita.getObservaciones() != null ? cita.getObservaciones() : "");

        cmbClienta.getItems().stream()
                .filter(c -> c.getIdClienta() == cita.getIdClienta())
                .findFirst()
                .ifPresent(cmbClienta::setValue);

        cmbServicio.getItems().stream()
                .filter(s -> s.getIdServicio() == cita.getIdServicio())
                .findFirst()
                .ifPresent(cmbServicio::setValue);

        cmbEstado.getItems().stream()
                .filter(est -> est.getIdEstado() == cita.getIdEstado())
                .findFirst()
                .ifPresent(cmbEstado::setValue);

        if (cita.getFechaHora() != null) {
            dpFecha.setValue(cita.getFechaHora().toLocalDate());
            String horaStr = cita.getFechaHora().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm"));
            actualizarHorasDisponibles(cita.getFechaHora().toLocalDate(), horaStr);
        }
        recalcularMontos();
    }

    @FXML
    public void guardarCita() {
        Cita cita = construirCitaDesdeFormulario(false);
        if (cita == null) {
            return;
        }
        try {
            if (citaDAO.insertar(cita)) {
                mostrarAlerta(Alert.AlertType.INFORMATION, "Cita agendada", "La cita se registró correctamente.");
                cargarDatosIniciales();
                limpiarFormulario();
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar cita", e.getMessage());
        }
    }

    @FXML
    public void actualizarCita() {
        if (citaSeleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Selecciona una cita de la tabla para actualizarla.");
            return;
        }
        Cita cita = construirCitaDesdeFormulario(true);
        if (cita == null) {
            return;
        }
        cita.setIdCita(citaSeleccionada.getIdCita());
        try {
            if (citaDAO.actualizar(cita)) {
                mostrarAlerta(Alert.AlertType.INFORMATION, "Cita actualizada", "Los cambios se guardaron en la base de datos.");
                cargarDatosIniciales();
                limpiarFormulario();
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al actualizar cita", e.getMessage());
        }
    }

    @FXML
    public void eliminarCita() {
        if (citaSeleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Selecciona una cita de la tabla para eliminarla.");
            return;
        }
        try {
            if (citaDAO.eliminar(citaSeleccionada.getIdCita())) {
                mostrarAlerta(Alert.AlertType.INFORMATION, "Cita eliminada", "La cita fue eliminada.");
                cargarDatosIniciales();
                limpiarFormulario();
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar cita", e.getMessage());
        }
    }

    private Cita construirCitaDesdeFormulario(boolean esEdicion) {
        String codigo = txtCodigoCita.getText() != null ? txtCodigoCita.getText().trim() : "";
        Clienta clienta = cmbClienta.getValue();
        TipoServicio servicio = cmbServicio.getValue();
        EstadoCita estado = cmbEstado.getValue();
        LocalDate fecha = dpFecha.getValue();
        String hora = cmbHora.getValue();

        if (codigo.isEmpty() || clienta == null || servicio == null || estado == null || fecha == null || hora == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campos incompletos",
                    "Completa código, clienta, servicio, estado, fecha y hora disponible.");
            return null;
        }

        double decoracion = parsearDecimalSeguro(txtDecoracion.getText());
        double descuento = parsearDecimalSeguro(txtDescuento.getText());
        double abono = parsearDecimalSeguro(txtAbono.getText());
        double total = parsearDecimalSeguro(txtTotal.getText());
        double saldo = parsearDecimalSeguro(txtSaldo.getText());

        LocalTime horaLocal = LocalTime.parse(hora);
        LocalDateTime fechaHora = LocalDateTime.of(fecha, horaLocal);

        Cita cita = new Cita();
        cita.setCodigoCita(codigo);
        cita.setIdClienta(clienta.getIdClienta());
        cita.setIdServicio(servicio.getIdServicio());
        cita.setIdEstado(estado.getIdEstado());
        cita.setFechaHora(fechaHora);
        cita.setValorDecoracion(decoracion);
        cita.setDescuentoAplicado(descuento);
        cita.setValorTotal(total);
        cita.setAbono(abono);
        cita.setSaldoPendiente(saldo);
        cita.setObservaciones(txtObservaciones.getText() != null ? txtObservaciones.getText().trim() : "");
        return cita;
    }

    @FXML
    public void limpiarFormulario() {
        citaSeleccionada = null;
        tblCitas.getSelectionModel().clearSelection();
        txtCodigoCita.clear();
        cmbClienta.getSelectionModel().clearSelection();
        cmbServicio.getSelectionModel().clearSelection();
        if (!cmbEstado.getItems().isEmpty()) {
            cmbEstado.getSelectionModel().selectFirst();
        }
        dpFecha.setValue(null);
        cmbHora.getItems().clear();
        txtDecoracion.setText("0");
        txtDescuento.setText("0");
        txtAbono.setText("0");
        txtObservaciones.clear();
        recalcularMontos();
    }

    @FXML
    public void registrarClienta() {
        String codigo = txtCodigoClienta.getText() != null ? txtCodigoClienta.getText().trim() : "";
        String nombre = txtNombreClienta.getText() != null ? txtNombreClienta.getText().trim() : "";
        String telefono = txtTelefonoClienta.getText() != null ? txtTelefonoClienta.getText().trim() : "";
        String correo = txtCorreoClienta.getText() != null ? txtCorreoClienta.getText().trim() : "";

        if (codigo.isEmpty() || nombre.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos requeridos", "Ingresa al menos el código y el nombre completo de la clienta.");
            return;
        }

        Clienta c = new Clienta();
        c.setCodigoClienta(codigo);
        c.setNombreCompleto(nombre);
        c.setTelefono(telefono);
        c.setCorreo(correo);

        try {
            if (clientaDAO.insertar(c)) {
                mostrarAlerta(Alert.AlertType.INFORMATION, "Clienta registrada", "La clienta se guardó correctamente.");
                limpiarFormClienta();
                cargarDatosIniciales();
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al registrar clienta", e.getMessage());
        }
    }

    @FXML
    public void limpiarFormClienta() {
        txtCodigoClienta.clear();
        txtNombreClienta.clear();
        txtTelefonoClienta.clear();
        txtCorreoClienta.clear();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}s