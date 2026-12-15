package com.gestionpadel.gestionpadel;

import dao.ReservaDAO;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import model.Reserva;
import model.Usuario;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

/**
 * Panel del usuario normal: reservar pista y ver / cancelar sus reservas.
 */
public class UsuarioController {

    // ---------- Cables con el FXML (fx:id) ----------
    @FXML private Label lblBienvenida;
    @FXML private DatePicker dpFecha;
    @FXML private GridPane gridHorarios;
    @FXML private Label lblResumenReserva;
    @FXML private Label lblMensaje;

    @FXML private TableView<Reserva> tablaReservas;
    @FXML private TableColumn<Reserva, Integer> colIdReserva;
    @FXML private TableColumn<Reserva, String> colPista;
    @FXML private TableColumn<Reserva, String> colFecha;
    @FXML private TableColumn<Reserva, String> colHora;

    // ---------- Horario del club ----------
    private static final int HORA_APERTURA = 9;   // primera reserva a las 9:00
    private static final int HORA_CIERRE = 22;    // última reserva a las 21:00 (acaba a las 22:00)
    private static final int HORAS_POR_FILA = 7;  // botones de hora por fila en la cuadrícula

    // ---------- Datos de la pantalla ----------
    private Usuario usuario;        // el usuario que ha iniciado sesión
    private String tipoElegido;     // null mientras no se haya elegido ninguna tarjeta
    private int precioElegido;
    private LocalTime horaElegida;  // null mientras no se haya elegido ninguna hora

    private final ReservaDAO reservaDAO = new ReservaDAO();
    private final DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // Se ejecuta automáticamente al cargar el FXML
    @FXML
    public void initialize() {
        // Columnas de "Mis reservas": el texto es el nombre del getter sin "get"
        colIdReserva.setCellValueFactory(new PropertyValueFactory<>("idReserva"));
        colPista.setCellValueFactory(new PropertyValueFactory<>("nombrePista"));
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fechaTexto"));
        colHora.setCellValueFactory(new PropertyValueFactory<>("horario"));

        actualizarResumen();
    }

    // Lo llama HelloController después del login.
    // Las reservas se cargan AQUÍ y no en initialize(), porque necesitamos saber quién es el usuario.
    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
        lblBienvenida.setText("Bienvenido/a, " + usuario.getNombre());
        cargarMisReservas();
    }

    // =====================================================
    //            PESTAÑA "RESERVAR PISTA"
    // =====================================================

    // ---------- Botones "Elegir" de cada tarjeta ----------
    @FXML
    private void onElegirIndividual() {
        seleccionarTipo("Individual", 16);
    }

    @FXML
    private void onElegirExterior() {
        seleccionarTipo("Exterior", 20);
    }

    @FXML
    private void onElegirPanoramica() {
        seleccionarTipo("Panorámica", 30);
    }

    @FXML
    private void onElegirPremium() {
        seleccionarTipo("Premium", 40);
    }

    // Guarda el tipo elegido y vuelve a pintar las horas
    private void seleccionarTipo(String tipo, int precio) {
        tipoElegido = tipo;
        precioElegido = precio;
        horaElegida = null;
        lblMensaje.setText("");
        cargarHoras();
        actualizarResumen();
    }

    // Se ejecuta al elegir un día en el calendario
    @FXML
    private void onCambiarFecha() {
        horaElegida = null;
        lblMensaje.setText("");
        cargarHoras();
        actualizarResumen();
    }

    // Crea un botón por cada hora: activo si queda alguna pista libre, gris si no.
    private void cargarHoras() {
        gridHorarios.getChildren().clear();   // borramos los botones de antes
        LocalDate fecha = dpFecha.getValue();

        if (tipoElegido != null && fecha != null) {
            try {
                int posicion = 0;
                for (int h = HORA_APERTURA; h < HORA_CIERRE; h++) {
                    LocalTime hora = LocalTime.of(h, 0);
                    Button boton = new Button(hora.toString());   // "09:00", "10:00"...

                    boolean yaPasada = LocalDateTime.of(fecha, hora).isBefore(LocalDateTime.now());
                    boolean hayPistaLibre = !yaPasada
                            && reservaDAO.buscarPistaLibre(tipoElegido, fecha, hora) != 0;

                    boton.setDisable(!hayPistaLibre);          // si no hay pista libre, botón gris
                    boton.setOnAction(e -> elegirHora(hora));  // al pulsarlo, se elige esta hora

                    // columna y fila dentro de la cuadrícula
                    gridHorarios.add(boton, posicion % HORAS_POR_FILA, posicion / HORAS_POR_FILA);
                    posicion++;
                }
            } catch (SQLException e) {
                lblMensaje.setText("No se han podido consultar las horas libres.");
                e.printStackTrace();
            }
        }
    }

    private void elegirHora(LocalTime hora) {
        horaElegida = hora;
        lblMensaje.setText("");
        actualizarResumen();
    }

    // Escribe en lblResumenReserva lo que lleva elegido el usuario
    private void actualizarResumen() {
        LocalDate fecha = dpFecha.getValue();

        if (tipoElegido == null) {
            lblResumenReserva.setText("Elige un tipo de pista.");
        } else if (fecha == null) {
            lblResumenReserva.setText("Has elegido: " + tipoElegido + ". Ahora elige una fecha.");
        } else if (horaElegida == null) {
            lblResumenReserva.setText("Has elegido: " + tipoElegido + " — " + fecha.format(formatoFecha)
                    + ". Ahora elige una hora.");
        } else {
            lblResumenReserva.setText("Has elegido: " + tipoElegido
                    + " — " + fecha.format(formatoFecha)
                    + " — " + horaElegida + " a " + horaElegida.plusHours(1)
                    + " — " + precioElegido + " €");
        }
    }

    @FXML
    private void onConfirmarReserva() {
        LocalDate fecha = dpFecha.getValue();

        if (tipoElegido == null || fecha == null || horaElegida == null) {
            lblMensaje.setText("Elige un tipo de pista, una fecha y una hora antes de confirmar.");
        } else if (fecha.isBefore(LocalDate.now())) {
            lblMensaje.setText("No puedes reservar en una fecha pasada.");
        } else {
            try {
                // Volvemos a buscar justo ahora, por si otra persona la ha reservado mientras tanto
                int idPista = reservaDAO.buscarPistaLibre(tipoElegido, fecha, horaElegida);

                if (idPista == 0) {
                    lblMensaje.setText("Lo sentimos, ya no quedan pistas libres a esa hora.");
                } else {
                    Reserva reserva = new Reserva(0, fecha, horaElegida, horaElegida.plusHours(1),
                            usuario.getIdUsuario(), idPista);
                    reservaDAO.insertar(reserva);

                    mostrarInfo("¡Reserva confirmada!\n" + tipoElegido + " — "
                            + fecha.format(formatoFecha) + " a las " + horaElegida);

                    horaElegida = null;
                    cargarHoras();          // esa hora puede quedar ocupada
                    actualizarResumen();
                    cargarMisReservas();    // aparece en la pestaña "Mis reservas"
                }
            } catch (SQLException e) {
                lblMensaje.setText("Error al guardar la reserva.");
                e.printStackTrace();
            }
        }
    }

    // =====================================================
    //            PESTAÑA "MIS RESERVAS"
    // =====================================================

    private void cargarMisReservas() {
        try {
            tablaReservas.setItems(FXCollections.observableArrayList(
                    reservaDAO.listarPorUsuario(usuario.getIdUsuario())));
        } catch (SQLException e) {
            mostrarInfo("No se han podido cargar tus reservas.");
            e.printStackTrace();
        }
    }

    // Está en la pestaña "Mis reservas", donde no se ve lblMensaje, por eso usamos Alert
    @FXML
    private void onCancelarReserva() {
        Reserva seleccionada = tablaReservas.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            mostrarInfo("Selecciona una reserva de la tabla.");
        } else if (confirmar("¿Seguro que quieres cancelar la reserva del "
                + seleccionada.getFechaTexto() + " a las " + seleccionada.getHoraInicio() + "?")) {
            try {
                reservaDAO.eliminar(seleccionada.getIdReserva());
                cargarMisReservas();
                cargarHoras();   // esa hora vuelve a quedar libre
                mostrarInfo("Reserva cancelada.");
            } catch (SQLException e) {
                mostrarInfo("No se ha podido cancelar la reserva.");
                e.printStackTrace();
            }
        }
    }

    // =====================================================
    //            OTROS
    // =====================================================

    // Vuelve a la pantalla de login
    @FXML
    private void onCerrarSesion() {
        try {
            FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
            Scene scene = new Scene(loader.load(), 380, 400);
            Stage stage = (Stage) lblBienvenida.getScene().getWindow();
            stage.setTitle("Gestión de pádel");
            stage.setScene(scene);
            stage.centerOnScreen();
        } catch (IOException e) {
            lblMensaje.setText("Error al volver al login.");
            e.printStackTrace();
        }
    }

    private void mostrarInfo(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, mensaje);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    private boolean confirmar(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, mensaje);
        alert.setHeaderText(null);
        Optional<ButtonType> respuesta = alert.showAndWait();
        return respuesta.isPresent() && respuesta.get() == ButtonType.OK;
    }
}
