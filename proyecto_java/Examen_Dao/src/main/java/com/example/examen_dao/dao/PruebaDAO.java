package com.example.examen_dao.dao;

import com.example.examen_dao.model.Cita;
import com.example.examen_dao.model.Clienta;
import com.example.examen_dao.model.EstadoCita;
import com.example.examen_dao.model.TipoServicio;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class PruebaDAO {

    public static void main(String[] args) {
        ClientaDAO clientaDAO = new ClientaDAO();
        TipoServicioDAO servicioDAO = new TipoServicioDAO();
        EstadoCitaDAO estadoDAO = new EstadoCitaDAO();
        CitaDAO citaDAO = new CitaDAO();

        try {
            List<TipoServicio> servicios = servicioDAO.listarTodos();
            System.out.println("Servicios encontrados: " + servicios.size());
            for (TipoServicio s : servicios) {
                System.out.println(" - " + s.getIdServicio() + ": " + s.getNombreServicio() + " ($" + s.getPrecioBase() + ")");
            }

            List<EstadoCita> estados = estadoDAO.listarOrdenados();
            System.out.println("Estados encontrados: " + estados.size());
            for (EstadoCita e : estados) {
                System.out.println(" - " + e.getOrdenFlujo() + ". " + e.getNombreEstado());
            }

            List<Clienta> clientasIniciales = clientaDAO.listarTodas();
            System.out.println("Clientas encontradas al inicio: " + clientasIniciales.size());

            List<Cita> citasIniciales = citaDAO.listarTodas();
            System.out.println("Citas encontradas al inicio: " + citasIniciales.size());

            // 1. Insertar clienta de prueba
            Clienta nuevaClienta = new Clienta();
            nuevaClienta.setCodigoClienta("CL-TEST-01");
            nuevaClienta.setNombreCompleto("Clienta Prueba");
            nuevaClienta.setTelefono("+56911112222");
            nuevaClienta.setCorreo("prueba@correo.cl");

            boolean clientaInsertada = clientaDAO.insertar(nuevaClienta);
            System.out.println("¿Clienta insertada?: " + clientaInsertada);

            // Buscar el ID de la clienta recién insertada
            int idClientaPrueba = -1;
            for (Clienta c : clientaDAO.listarTodas()) {
                if ("CL-TEST-01".equals(c.getCodigoClienta())) {
                    idClientaPrueba = c.getIdClienta();
                    break;
                }
            }
            System.out.println("ID Clienta prueba: " + idClientaPrueba);

            // 2. Insertar cita de prueba si se encontró la clienta y hay servicios
            if (idClientaPrueba != -1 && !servicios.isEmpty()) {
                TipoServicio primerServicio = servicios.get(0);
                LocalDateTime fechaPrueba = LocalDateTime.now().plusDays(1).withHour(11).withMinute(0).withSecond(0).withNano(0);

                if (!citaDAO.existeCitaEnHorario(fechaPrueba)) {
                    Cita nuevaCita = new Cita();
                    nuevaCita.setCodigoCita("CT-TEST-01");
                    nuevaCita.setIdClienta(idClientaPrueba);
                    nuevaCita.setIdServicio(primerServicio.getIdServicio());
                    nuevaCita.setIdEstado(1); // 1 = Agendada
                    nuevaCita.setFechaHora(fechaPrueba);
                    nuevaCita.setValorDecoracion(0.0);
                    nuevaCita.setDescuentoAplicado(0.0);
                    nuevaCita.setValorTotal(primerServicio.getPrecioBase());
                    nuevaCita.setAbono(5000.0);
                    nuevaCita.setObservaciones("Cita de prueba desde PruebaDAO");

                    boolean citaInsertada = citaDAO.insertar(nuevaCita);
                    System.out.println("¿Cita insertada?: " + citaInsertada);
                } else {
                    System.out.println("Ya existe una cita en ese horario de prueba.");
                }
            }

            // 3. Consultar nuevamente clientas y citas
            System.out.println("Clientas encontradas ahora: " + clientaDAO.listarTodas().size());
            List<Cita> citasFinales = citaDAO.listarTodas();
            System.out.println("Citas encontradas ahora: " + citasFinales.size());
            for (Cita ct : citasFinales) {
                System.out.println(" - " + ct.getCodigoCita() + " | Clienta: " + ct.getNombreClienta()
                        + " | Servicio: " + ct.getNombreServicio()
                        + " | Estado: " + ct.getNombreEstado()
                        + " | Saldo: $" + ct.getSaldoPendiente());
            }

        } catch (SQLException e) {
            System.err.println("Error al consultar/insertar en Oracle: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
