package com.gestionpadel.gestionpadel;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import model.Usuario;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Panel del usuario normal.

 */
public class UsuarioController {

    // ---------- Cables con el FXML (fx:id) ----------
    @FXML private Label lblBienvenida;
    @FXML private DatePicker dpFecha;
    @FXML private Label lblResumenReserva;
    @FXML private Label lblMensaje;

    // ---------- Datos de la pantalla ----------
    private Usuario usuario;        // el usuario que ha iniciado sesión
    private String tipoElegido;     // null mientras no se haya elegido ninguna tarjeta
    private int precioElegido;

    private final DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // Se ejecuta automáticamente al cargar el FXML
    @FXML
    public void initialize() {
        actualizarResumen();
    }

    // Lo llama HelloController después del login
    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
        lblBienvenida.setText("Bienvenido/a, " + usuario.getNombre());
    }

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

    // Guarda el tipo elegido y actualiza el resumen
    private void seleccionarTipo(String tipo, int precio) {
        tipoElegido = tipo;
        precioElegido = precio;
        lblMensaje.setText("");
        actualizarResumen();
    }

    // Se ejecuta al elegir un día en el calendario
    @FXML
    private void onCambiarFecha() {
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
        } else {
            lblResumenReserva.setText("Has elegido: " + tipoElegido
                    + " — " + fecha.format(formatoFecha)
                    + " — " + precioElegido + " €/hora");
        }
    }

    @FXML
    private void onConfirmarReserva() {
        if (tipoElegido == null || dpFecha.getValue() == null) {
            lblMensaje.setText("Elige un tipo de pista y una fecha antes de confirmar.");
        } else {
            lblMensaje.setText(" .");
        }
    }

    // Está en la pestaña "Mis reservas", donde no se ve lblMensaje, por eso usamos un Alert
    @FXML
    private void onCancelarReserva() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION,
                "Las reservas estarán disponibles próximamente (Sprint 4).");
        alert.setHeaderText(null);
        alert.showAndWait();
    }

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
}