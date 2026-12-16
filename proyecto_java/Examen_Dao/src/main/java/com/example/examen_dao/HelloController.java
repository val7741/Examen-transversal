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