package com.gestionpadel.gestionpadel;

import dao.UsuarioDAO;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import model.Usuario;

import java.io.IOException;
import java.sql.SQLException;

public class HelloController {

    @FXML
    private TextField txtUsuario;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private Label lblMensaje;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @FXML
    protected void onLoginButtonClick() {

        String email = txtUsuario.getText().trim();
        String contrasena = txtPassword.getText();

        lblMensaje.setTextFill(Color.RED);

        // Comprobamos si algún campo está vacío
        if (email.isEmpty() || contrasena.isEmpty()) {
            lblMensaje.setText("Por favor, rellena todos los campos.");

        } else {
            try {
                Usuario usuario = usuarioDAO.login(email, contrasena);

                if (usuario == null) {
                    lblMensaje.setText("Email o contraseña incorrectos.");

                } else if (usuario.esAdmin()) {
                    abrirPanelAdmin(usuario);

                } else {
                    abrirPanelUsuario(usuario);
                }

            } catch (SQLException e) {
                lblMensaje.setText("Error al conectar con la base de datos.");
                e.printStackTrace();

            } catch (IOException e) {
                lblMensaje.setText("Error al abrir el panel.");
                e.printStackTrace();
            }
        }
    }

    // Enlace "¿Olvidaste tu contraseña?": no enviamos emails, la cambia el administrador
    @FXML
    protected void onOlvidarContrasena() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION,
                "Pide al administrador del club que te cambie la contraseña.");
        alert.setHeaderText(null);
        alert.setTitle("PadelHub");
        alert.showAndWait();
    }

    // Abrir el panel del administrador
    private void abrirPanelAdmin(Usuario admin) throws IOException {

        FXMLLoader loader = new FXMLLoader(
                HelloApplication.class.getResource("admin-view.fxml"));

        Scene scene = new Scene(loader.load(), 1150, 650);

        AdminController controller = loader.getController();
        controller.setAdmin(admin);

        Stage stage = (Stage) txtUsuario.getScene().getWindow();

        stage.setTitle("PadelHub - Administración");
        stage.setScene(scene);
        stage.centerOnScreen();
    }

    // Abrir el panel del usuario normal
    private void abrirPanelUsuario(Usuario usuario) throws IOException {

        FXMLLoader loader = new FXMLLoader(
                HelloApplication.class.getResource("usuario-view.fxml"));

        Scene scene = new Scene(loader.load(), 1150, 760);

        UsuarioController controller = loader.getController();
        controller.setUsuario(usuario);

        Stage stage = (Stage) txtUsuario.getScene().getWindow();

        stage.setTitle("PadelHub");
        stage.setScene(scene);
        stage.centerOnScreen();
    }
}