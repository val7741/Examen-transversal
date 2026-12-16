package com.example.examen_dao;

import com.example.examen_dao.dao.CitaDAO;
import com.example.examen_dao.dao.ClientaDAO;
import com.example.examen_dao.dao.EstadoCitaDAO;
import com.example.examen_dao.dao.TipoServicioDAO;
import com.example.examen_dao.model.Cita;
import com.example.examen_dao.model.Clienta;
import com.example.examen_dao.model.EstadoCita;
import com.example.examen_dao.model.TipoServicio;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class HelloController {

    private static final List<String> HORARIOS_PERMITIDOS = List.of(
            "10:00", "12:00", "14:00", "16:00", "18:00", "20:00"
    );

    // Clientas
    @FXML private TextField txtNombreClienta;
    @FXML private TextField txtTelefonoClienta;
    @FXML private TextField txtCorreoClienta;
    @FXML private TableView<Clienta> tblClientas;
    @FXML private TableColumn<Clienta, String> colCodClienta;
    @FXML private TableColumn<Clienta, String> colNomClienta;
    @FXML private TableColumn<Clienta, String> colTelClienta;
    @FXML private TableColumn<Clienta, String> colCorClienta;

    // Citas
    @FXML private ComboBox<Clienta> cmbClienta;
    @FXML private ComboBox<TipoServicio> cmbServicio;
    @FXML private ComboBox<EstadoCita> cmbEstado;
    @FXML private DatePicker dpFechaCita;
    @FXML private ComboBox<String> cmbHoraCita;
    @FXML private TextField txtDecoracion;
    @FXML private TextField txtAbono;
    @FXML private TextField txtObservaciones;
    @FXML private Label lblResumenMontos;
    @FXML private TableView<Cita> tblCitas;
    @FXML private TableColumn<Cita, String> colCodCita;
    @FXML private TableColumn<Cita, String> colCitaClienta;
    @FXML private TableColumn<Cita, String> colCitaServicio;
    @FXML private TableColumn<Cita, String> colCitaEstado;
    @FXML private TableColumn<Cita, String> colCitaFecha;
    @FXML private TableColumn<Cita, String> colCitaDescuento;
    @FXML private TableColumn<Cita, String> colCitaMotivoDesc;
    @FXML private TableColumn<Cita, String> colCitaTotal;
    @FXML private TableColumn<Cita, String> colCitaSaldo;

    @FXML private Label lblEstado;

    private final ClientaDAO clientaDAO = new ClientaDAO();
    private final CitaDAO citaDAO = new CitaDAO();
    private final TipoServicioDAO servicioDAO = new TipoServicioDAO();
    private final EstadoCitaDAO estadoDAO = new EstadoCitaDAO();

    private List<Cita> citasActuales = new ArrayList<>();
    private Clienta clientaSeleccionada = null;
    private Cita citaSeleccionada = null;

    @FXML
    public void initialize() {
        configurarTablasYCombos();
        configurarListeners();
        cargarDatos();
    }

    private void configurarTablasYCombos() {
        colCodClienta.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigoClienta()));
        colNomClienta.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombreCompleto()));
        colTelClienta.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTelefono()));
        colCorClienta.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCorreo()));

        colCodCita.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigoCita()));
        colCitaClienta.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombreClienta()));
        colCitaServicio.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombreServicio()));
        colCitaEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombreEstado()));
        colCitaFecha.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getFechaHora() != null
                        ? d.getValue().getFechaHora().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"))
                        : ""
        ));
        colCitaDescuento.setCellValueFactory(d -> new SimpleStringProperty(formatearDescuentoCita(d.getValue())));
        colCitaMotivoDesc.setCellValueFactory(d -> new SimpleStringProperty(describirMotivoDescuentoCita(d.getValue())));
        colCitaTotal.setCellValueFactory(d -> new SimpleStringProperty(String.format("$%.0f", d.getValue().getValorTotal())));
        colCitaSaldo.setCellValueFactory(d -> new SimpleStringProperty(String.format("$%.0f", d.getValue().getSaldoPendiente())));

        cmbClienta.setConverter(new StringConverter<>() {
            @Override
            public String toString(Clienta c) {
                return c == null ? "" : c.getNombreCompleto() + " (" + c.getCodigoClienta() + ")";
            }
            @Override
            public Clienta fromString(String s) { return null; }
        });

        cmbServicio.setConverter(new StringConverter<>() {
            @Override
            public String toString(TipoServicio s) {
                return s == null ? "" : s.getNombreServicio() + " ($" + String.format("%.0f", s.getPrecioBase()) + ")";
            }
            @Override
            public TipoServicio fromString(String s) { return null; }
        });

        cmbEstado.setConverter(new StringConverter<>() {
            @Override
            public String toString(EstadoCita e) {
                return e == null ? "" : e.getNombreEstado();
            }
            @Override
            public EstadoCita fromString(String s) { return null; }
        });
    }

    private void configurarListeners() {
        cmbServicio.valueProperty().addListener((obs, oldVal, newVal) -> actualizarMontosEnPantalla());
        txtDecoracion.textProperty().addListener((obs, oldVal, newVal) -> actualizarMontosEnPantalla());
        txtAbono.textProperty().addListener((obs, oldVal, newVal) -> actualizarMontosEnPantalla());
        dpFechaCita.valueProperty().addListener((obs, oldVal, newVal) -> actualizarHorasDisponibles(null));

        tblClientas.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, nueva) -> {
            clientaSeleccionada = nueva;
            if (nueva != null) {
                txtNombreClienta.setText(nueva.getNombreCompleto());
                txtTelefonoClienta.setText(nueva.getTelefono() != null ? nueva.getTelefono() : "");
                txtCorreoClienta.setText(nueva.getCorreo() != null ? nueva.getCorreo() : "");
                lblEstado.setText("Clienta seleccionada: " + nueva.getNombreCompleto());
            }
        });

        tblCitas.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, nueva) -> {
            citaSeleccionada = nueva;
            if (nueva != null) {
                cargarCitaEnFormulario(nueva);
                lblEstado.setText("Cita seleccionada: " + nueva.getCodigoCita());
            }
        });
    }

    private void cargarCitaEnFormulario(Cita cita) {
        for (Clienta c : cmbClienta.getItems()) {
            if (c.getIdClienta() == cita.getIdClienta()) {
                cmbClienta.setValue(c);
                break;
            }
        }
        for (TipoServicio s : cmbServicio.getItems()) {
            if (s.getIdServicio() == cita.getIdServicio()) {
                cmbServicio.setValue(s);
                break;
            }
        }
        for (EstadoCita e : cmbEstado.getItems()) {
            if (e.getIdEstado() == cita.getIdEstado()) {
                cmbEstado.setValue(e);
                break;
            }
        }

        String horaActual = null;
        if (cita.getFechaHora() != null) {
            dpFechaCita.setValue(cita.getFechaHora().toLocalDate());
            horaActual = cita.getFechaHora().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm"));
        } else {
            dpFechaCita.setValue(null);
        }

        actualizarHorasDisponibles(horaActual);
        if (horaActual != null && cmbHoraCita.getItems().contains(horaActual)) {
            cmbHoraCita.setValue(horaActual);
        }

        txtDecoracion.setText(String.format("%.0f", cita.getValorDecoracion()));
        txtAbono.setText(String.format("%.0f", cita.getAbono()));
        txtObservaciones.setText(cita.getObservaciones() != null ? cita.getObservaciones() : "");
        actualizarMontosEnPantalla();
    }

    private void actualizarHorasDisponibles(String horaPermitidaExtra) {
        LocalDate fechaSeleccionada = dpFechaCita.getValue();
        String horaPrevia = cmbHoraCita.getValue();
        int idCitaExcluir = citaSeleccionada != null ? citaSeleccionada.getIdCita() : -1;

        Set<String> horasOcupadas = new HashSet<>();
        if (fechaSeleccionada != null) {
            for (Cita c : citasActuales) {
                if (c.getIdCita() == idCitaExcluir) {
                    continue;
                }
                if (c.getFechaHora() != null && c.getFechaHora().toLocalDate().equals(fechaSeleccionada)) {
                    String hhmm = c.getFechaHora().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm"));
                    horasOcupadas.add(hhmm);
                }
            }
        }

        List<String> disponibles = new ArrayList<>();
        for (String h : HORARIOS_PERMITIDOS) {
            if (!horasOcupadas.contains(h) || h.equals(horaPermitidaExtra)) {
                disponibles.add(h);
            }
        }

        cmbHoraCita.setItems(FXCollections.observableArrayList(disponibles));
        if (horaPrevia != null && disponibles.contains(horaPrevia)) {
            cmbHoraCita.setValue(horaPrevia);
        } else {
            cmbHoraCita.setValue(null);
        }
    }

    private String formatearDescuentoCita(Cita cita) {
        double desc = cita.getDescuentoAplicado();
        if (desc <= 0) {
            return "$0";
        }
        double baseEstimada = cita.getValorTotal() + desc;
        if (baseEstimada > 0) {
            int pct = (int) Math.round((desc / baseEstimada) * 100.0);
            if (pct > 0) {
                return String.format("$%.0f (%d%%)", desc, pct);
            }
        }
        return String.format("$%.0f", desc);
    }

    private String describirMotivoDescuentoCita(Cita cita) {
        double desc = cita.getDescuentoAplicado();
        if (desc <= 0) {
            return "Sin descuento";
        }
        double subtotalSinDescuento = cita.getValorTotal() + desc;
        boolean supera35Mil = subtotalSinDescuento > 35000.0;
        boolean abonoTotal = cita.getSaldoPendiente() <= 0.01 && cita.getAbono() > 0;

        if (supera35Mil && abonoTotal) {
            return "Servicio > $35.000 (10%) + Abono total (10%)";
        }
        if (supera35Mil) {
            return "Servicio > $35.000 (10%)";
        }
        if (abonoTotal) {
            return "Abono total (10%)";
        }
        return "Descuento aplicado";
    }

    private double calcularPorcentajeDescuento(double pagoTotalServicio, double abono) {
        if (pagoTotalServicio <= 0) {
            return 0.0;
        }
        double porcentajeBase = pagoTotalServicio > 35000.0 ? 0.10 : 0.0;
        double porcentajeConAbonoTotal = Math.min(0.20, porcentajeBase + 0.10);
        double montoSiAbonaTotal = pagoTotalServicio * (1.0 - porcentajeConAbonoTotal);

        double porcentajeFinal = porcentajeBase;
        if (abono > 0 && abono >= montoSiAbonaTotal) {
            porcentajeFinal = porcentajeConAbonoTotal;
        }
        return porcentajeFinal;
    }

    private void actualizarMontosEnPantalla() {
        TipoServicio servicio = cmbServicio.getValue();
        double precioBase = servicio != null ? servicio.getPrecioBase() : 0.0;
        double decoracion = Math.max(0.0, parseDoubleOrZero(txtDecoracion.getText()));
        double abono = Math.max(0.0, parseDoubleOrZero(txtAbono.getText()));

        double pagoTotalServicio = precioBase + decoracion;
        double porcentajeDesc = calcularPorcentajeDescuento(pagoTotalServicio, abono);
        double montoDescuento = pagoTotalServicio * porcentajeDesc;
        double conDescuento = Math.max(0.0, pagoTotalServicio - montoDescuento);
        double total = conDescuento;
        double saldo = Math.max(0.0, total - abono);

        double porcentajeBase = pagoTotalServicio > 35000.0 ? 0.10 : 0.0;
        double porcentajeSiAbonaTotal = Math.min(0.20, porcentajeBase + 0.10);
        int pctSiAbonaTotal = (int) Math.round(porcentajeSiAbonaTotal * 100);
        double montoSugeridoAbonoTotal = Math.max(0.0, pagoTotalServicio * (1.0 - porcentajeSiAbonaTotal));

        int pctActual = (int) Math.round(porcentajeDesc * 100);
        lblResumenMontos.setText(String.format(
                "Pago total servicio: $%.0f | Descuento: $%.0f (%d%%) | Con descuento: $%.0f | Total: $%.0f | Saldo: $%.0f | Si abona el total (-%d%%): $%.0f",
                pagoTotalServicio, montoDescuento, pctActual, conDescuento, total, saldo, pctSiAbonaTotal, montoSugeridoAbonoTotal
        ));
    }

    private void cargarDatos() {
        try {
            List<Clienta> clientas = clientaDAO.listarTodas();
            tblClientas.setItems(FXCollections.observableArrayList(clientas));
            cmbClienta.setItems(FXCollections.observableArrayList(clientas));

            cmbServicio.setItems(FXCollections.observableArrayList(servicioDAO.listarTodos()));
            cmbEstado.setItems(FXCollections.observableArrayList(estadoDAO.listarOrdenados()));

            citasActuales = citaDAO.listarTodas();
            tblCitas.setItems(FXCollections.observableArrayList(citasActuales));
            actualizarHorasDisponibles(citaSeleccionada != null && citaSeleccionada.getFechaHora() != null
                    ? citaSeleccionada.getFechaHora().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm"))
                    : null);

            actualizarMontosEnPantalla();
            lblEstado.setText("Datos cargados desde Oracle.");
        } catch (SQLException e) {
            lblEstado.setText("Error al cargar datos: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    protected void onGuardarClienta() {
        try {
            String nombre = txtNombreClienta.getText().trim();
            String telefono = txtTelefonoClienta.getText().trim();
            String correo = txtCorreoClienta.getText().trim();

            if (nombre.isEmpty()) {
                lblEstado.setText("Ingresa el nombre de la clienta.");
                return;
            }

            String codigoAuto = generarCodigoAutomatico("CL", nombre);

            Clienta c = new Clienta();
            c.setCodigoClienta(codigoAuto);
            c.setNombreCompleto(nombre);
            c.setTelefono(telefono);
            c.setCorreo(correo);

            if (clientaDAO.insertar(c)) {
                onLimpiarClienta();
                cargarDatos();
                lblEstado.setText("Clienta guardada con código: " + codigoAuto);
            }
        } catch (SQLException e) {
            lblEstado.setText("Error al guardar clienta: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    protected void onEditarClienta() {
        if (clientaSeleccionada == null) {
            lblEstado.setText("Selecciona una clienta en la tabla para editar.");
            return;
        }
        try {
            String nombre = txtNombreClienta.getText().trim();
            String telefono = txtTelefonoClienta.getText().trim();
            String correo = txtCorreoClienta.getText().trim();

            if (nombre.isEmpty()) {
                lblEstado.setText("El nombre de la clienta no puede quedar vacío.");
                return;
            }

            clientaSeleccionada.setNombreCompleto(nombre);
            clientaSeleccionada.setTelefono(telefono);
            clientaSeleccionada.setCorreo(correo);

            if (clientaDAO.actualizar(clientaSeleccionada)) {
                onLimpiarClienta();
                cargarDatos();
                lblEstado.setText("Clienta actualizada correctamente.");
            }
        } catch (SQLException e) {
            lblEstado.setText("Error al editar clienta: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    protected void onEliminarClienta() {
        if (clientaSeleccionada == null) {
            lblEstado.setText("Selecciona una clienta en la tabla para eliminar.");
            return;
        }
        if (!confirmarAccion("Eliminar clienta", "¿Seguro que deseas eliminar a " + clientaSeleccionada.getNombreCompleto() + "?")) {
            return;
        }
        try {
            if (clientaDAO.eliminar(clientaSeleccionada.getIdClienta())) {
                onLimpiarClienta();
                cargarDatos();
                lblEstado.setText("Clienta eliminada correctamente.");
            }
        } catch (SQLException e) {
            lblEstado.setText("Error al eliminar clienta (revisa si tiene citas asociadas): " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    protected void onLimpiarClienta() {
        clientaSeleccionada = null;
        tblClientas.getSelectionModel().clearSelection();
        txtNombreClienta.clear();
        txtTelefonoClienta.clear();
        txtCorreoClienta.clear();
    }

    @FXML
    protected void onGuardarCita() {
        try {
            Clienta clienta = cmbClienta.getValue();
            TipoServicio servicio = cmbServicio.getValue();
            EstadoCita estado = cmbEstado.getValue();
            LocalDate fecha = dpFechaCita.getValue();
            String horaTexto = cmbHoraCita.getValue();

            if (clienta == null || servicio == null || estado == null || fecha == null || horaTexto == null || horaTexto.isEmpty()) {
                lblEstado.setText("Completa clienta, servicio, estado, fecha y hora.");
                return;
            }

            if (!HORARIOS_PERMITIDOS.contains(horaTexto)) {
                lblEstado.setText("Solo se permiten citas en: 10:00, 12:00, 14:00, 16:00, 18:00 y 20:00.");
                return;
            }

            LocalTime hora = LocalTime.parse(horaTexto, DateTimeFormatter.ofPattern("H:mm"));
            LocalDateTime fechaHora = LocalDateTime.of(fecha, hora);

            if (existeConflictoHorario(fechaHora, -1)) {
                lblEstado.setText("Ya existe una cita agendada en ese horario.");
                actualizarHorasDisponibles(null);
                return;
            }

            String codCitaAuto = generarCodigoAutomatico("CT", clienta.getNombreCompleto());
            double decoracion = Math.max(0.0, parseDoubleOrZero(txtDecoracion.getText()));
            double abono = Math.max(0.0, parseDoubleOrZero(txtAbono.getText()));
            double subtotal = servicio.getPrecioBase() + decoracion;
            double porcentajeDesc = calcularPorcentajeDescuento(subtotal, abono);
            double montoDescuento = subtotal * porcentajeDesc;
            double total = Math.max(0.0, subtotal - montoDescuento);

            Cita cita = new Cita();
            cita.setCodigoCita(codCitaAuto);
            cita.setIdClienta(clienta.getIdClienta());
            cita.setIdServicio(servicio.getIdServicio());
            cita.setIdEstado(estado.getIdEstado());
            cita.setFechaHora(fechaHora);
            cita.setValorDecoracion(decoracion);
            cita.setDescuentoAplicado(montoDescuento);
            cita.setValorTotal(total);
            cita.setAbono(abono);
            cita.setObservaciones(txtObservaciones.getText().trim());

            if (citaDAO.insertar(cita)) {
                onLimpiarCita();
                cargarDatos();
                lblEstado.setText("Cita agendada con código: " + codCitaAuto);
            }
        } catch (Exception e) {
            lblEstado.setText("Error al agendar cita: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    protected void onEditarCita() {
        if (citaSeleccionada == null) {
            lblEstado.setText("Selecciona una cita en la tabla para editar.");
            return;
        }
        try {
            Clienta clienta = cmbClienta.getValue();
            TipoServicio servicio = cmbServicio.getValue();
            EstadoCita estado = cmbEstado.getValue();
            LocalDate fecha = dpFechaCita.getValue();
            String horaTexto = cmbHoraCita.getValue();

            if (clienta == null || servicio == null || estado == null || fecha == null || horaTexto == null || horaTexto.isEmpty()) {
                lblEstado.setText("Completa clienta, servicio, estado, fecha y hora.");
                return;
            }

            if (!HORARIOS_PERMITIDOS.contains(horaTexto)) {
                lblEstado.setText("Solo se permiten citas en: 10:00, 12:00, 14:00, 16:00, 18:00 y 20:00.");
                return;
            }

            LocalTime hora = LocalTime.parse(horaTexto, DateTimeFormatter.ofPattern("H:mm"));
            LocalDateTime fechaHora = LocalDateTime.of(fecha, hora);

            if (existeConflictoHorario(fechaHora, citaSeleccionada.getIdCita())) {
                lblEstado.setText("Otra cita ya ocupa ese horario en esa fecha.");
                actualizarHorasDisponibles(null);
                return;
            }

            double decoracion = Math.max(0.0, parseDoubleOrZero(txtDecoracion.getText()));
            double abono = Math.max(0.0, parseDoubleOrZero(txtAbono.getText()));
            double subtotal = servicio.getPrecioBase() + decoracion;
            double porcentajeDesc = calcularPorcentajeDescuento(subtotal, abono);
            double montoDescuento = subtotal * porcentajeDesc;
            double total = Math.max(0.0, subtotal - montoDescuento);

            citaSeleccionada.setIdClienta(clienta.getIdClienta());
            citaSeleccionada.setIdServicio(servicio.getIdServicio());
            citaSeleccionada.setIdEstado(estado.getIdEstado());
            citaSeleccionada.setFechaHora(fechaHora);
            citaSeleccionada.setValorDecoracion(decoracion);
            citaSeleccionada.setDescuentoAplicado(montoDescuento);
            citaSeleccionada.setValorTotal(total);
            citaSeleccionada.setAbono(abono);
            citaSeleccionada.setObservaciones(txtObservaciones.getText().trim());

            if (citaDAO.actualizar(citaSeleccionada)) {
                String codEditado = citaSeleccionada.getCodigoCita();
                onLimpiarCita();
                cargarDatos();
                lblEstado.setText("Cita actualizada correctamente: " + codEditado);
            }
        } catch (Exception e) {
            lblEstado.setText("Error al editar cita: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    protected void onEliminarCita() {
        if (citaSeleccionada == null) {
            lblEstado.setText("Selecciona una cita en la tabla para eliminar.");
            return;
        }
        if (!confirmarAccion("Eliminar cita", "¿Seguro que deseas eliminar la cita " + citaSeleccionada.getCodigoCita() + "?")) {
            return;
        }
        try {
            if (citaDAO.eliminar(citaSeleccionada.getIdCita())) {
                onLimpiarCita();
                cargarDatos();
                lblEstado.setText("Cita eliminada correctamente.");
            }
        } catch (SQLException e) {
            lblEstado.setText("Error al eliminar cita: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    protected void onLimpiarCita() {
        citaSeleccionada = null;
        tblCitas.getSelectionModel().clearSelection();
        cmbHoraCita.setValue(null);
        txtDecoracion.setText("0");
        txtAbono.setText("0");
        txtObservaciones.clear();
        actualizarHorasDisponibles(null);
        actualizarMontosEnPantalla();
    }

    @FXML
    protected void onRefrescarTodo() {
        cargarDatos();
    }

    private boolean existeConflictoHorario(LocalDateTime fechaHora, int idCitaExcluir) {
        for (Cita c : citasActuales) {
            if (c.getIdCita() == idCitaExcluir) {
                continue;
            }
            if (fechaHora.equals(c.getFechaHora())) {
                return true;
            }
        }
        return false;
    }

    private boolean confirmarAccion(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        Optional<ButtonType> resultado = alerta.showAndWait();
        return resultado.isPresent() && resultado.get() == ButtonType.OK;
    }

    private String generarCodigoAutomatico(String prefijo, String nombreReferencia) {
        String limpio = (nombreReferencia == null ? "" : nombreReferencia.trim())
                .replaceAll("[^A-Za-z0-9]", "")
                .toUpperCase();
        String inicial = limpio.isEmpty() ? "X" : limpio.substring(0, 1);
        return prefijo + "-" + inicial + "-" + System.currentTimeMillis();
    }

    private double parseDoubleOrZero(String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            return 0.0;
        }
        try {
            return Double.parseDouble(valor.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}
