package com.gestionpadel.gestionpadel;

import dao.PistaDAO;
import dao.UsuarioDAO;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import model.Pista;
import model.Usuario;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

/**
 CRUD de usuarios y de pistas.
 */
public class AdminController {

    // Cabecera
    @FXML private Label lblBienvenida;

    //Usuarios
    @FXML private TableView<Usuario> tablaUsuarios;
    @FXML private TableColumn<Usuario, Integer> colIdUsuario;
    @FXML private TableColumn<Usuario, String> colNombreUsuario;
    @FXML private TableColumn<Usuario, String> colEmailUsuario;
    @FXML private TableColumn<Usuario, String> colRolUsuario;

    @FXML private TextField txtNombreUsuario;
    @FXML private TextField txtEmailUsuario;
    @FXML private TextField txtPasswordUsuario;
    @FXML private ComboBox<String> cbRolUsuario;

    // las pistas
    @FXML private TableView<Pista> tablaPistas;
    @FXML private TableColumn<Pista, Integer> colIdPista;
    @FXML private TableColumn<Pista, String> colNombrePista;
    @FXML private TableColumn<Pista, String> colTipoPista;
    @FXML private TableColumn<Pista, String> colEstadoPista;
    @FXML private TableColumn<Pista, Double> colPrecioPista;

    @FXML private TextField txtNombrePista;
    @FXML private TextField txtTipoPista;
    @FXML private TextField txtPrecioPista;
    @FXML private ComboBox<String> cbEstadoPista;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final PistaDAO pistaDAO = new PistaDAO();

    private Usuario admin; // el administrador que ha iniciado sesión

    // Se ejecuta automáticamente al cargar el FXML

    @FXML
    public void initialize() {

        // Configurar las columnas de usuarios
        colIdUsuario.setCellValueFactory(new PropertyValueFactory<>("idUsuario"));
        colNombreUsuario.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colEmailUsuario.setCellValueFactory(new PropertyValueFactory<>("email"));
        colRolUsuario.setCellValueFactory(new PropertyValueFactory<>("rol"));

        // Opciones del desplegable de rol
        cbRolUsuario.setItems(FXCollections.observableArrayList("usuario", "admin"));
        cbRolUsuario.setValue("usuario");

        // Al seleccionar un usuario, rellenar el formulario
        tablaUsuarios.getSelectionModel().selectedItemProperty().addListener(
                (obs, viejo, usuario) -> {
                    if (usuario != null) {
                        txtNombreUsuario.setText(usuario.getNombre());
                        txtEmailUsuario.setText(usuario.getEmail());
                        txtPasswordUsuario.setText(usuario.getPassword());
                        cbRolUsuario.setValue(usuario.getRol());
                    }
                }
        );

        // Configurar las columnas de pistas
        colIdPista.setCellValueFactory(new PropertyValueFactory<>("idPista"));
        colNombrePista.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colTipoPista.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colEstadoPista.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colPrecioPista.setCellValueFactory(new PropertyValueFactory<>("precio"));

        // Opciones del desplegable de estado (igual que el ENUM de MySQL)
        cbEstadoPista.setItems(FXCollections.observableArrayList("DISPONIBLE", "MANTENIMIENTO"));
        cbEstadoPista.setValue("DISPONIBLE");

        // Al seleccionar una pista, rellenar el formulario
        tablaPistas.getSelectionModel().selectedItemProperty().addListener(
                (obs, vieja, pista) -> {
                    if (pista != null) {
                        txtNombrePista.setText(pista.getNombre());
                        txtTipoPista.setText(pista.getTipo());
                        txtPrecioPista.setText(String.valueOf(pista.getPrecio()));
                        cbEstadoPista.setValue(pista.getEstado());
                    }
                }
        );

        // Mostrar los datos de MySQL en las tablas
        cargarUsuarios();
        cargarPistas();
    }

    public void setAdmin(Usuario admin) {
        this.admin = admin;
        lblBienvenida.setText("Administrador: " + admin.getNombre());
    }

    // Crud del usuario

    private void cargarUsuarios() {
        try {
            tablaUsuarios.setItems(FXCollections.observableArrayList(usuarioDAO.listar()));
        } catch (SQLException e) {
            mostrarError("No se han podido cargar los usuarios.\n" + e.getMessage());
        }
    }

    @FXML
    private void onAnadirUsuario() {
        Usuario u = leerFormularioUsuario();

        if (u != null) {
            try {
                usuarioDAO.insertar(u);
                cargarUsuarios();
                limpiarUsuario();
                mostrarInfo("Usuario añadido correctamente.");
            } catch (SQLException e) {
                mostrarError("No se ha podido añadir el usuario (¿email repetido?).\n" + e.getMessage());
            }
        }
    }

    @FXML
    private void onModificarUsuario() {
        Usuario seleccionado = tablaUsuarios.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarError("Selecciona un usuario de la tabla.");
        } else {
            Usuario u = leerFormularioUsuario();

            if (u != null) {
                u.setIdUsuario(seleccionado.getIdUsuario());
                try {
                    usuarioDAO.actualizar(u);
                    cargarUsuarios();
                    limpiarUsuario();
                    mostrarInfo("Usuario modificado correctamente.");
                } catch (SQLException e) {
                    mostrarError("No se ha podido modificar el usuario.\n" + e.getMessage());
                }
            }
        }
    }

    @FXML
    private void onEliminarUsuario() {
        Usuario seleccionado = tablaUsuarios.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarError("Selecciona un usuario de la tabla.");
        } else if (admin != null && seleccionado.getIdUsuario() == admin.getIdUsuario()) {
            mostrarError("No puees eliminar tu propio usuario.");
        } else if (confirmar("¿Seguro que quieres eliminar a " + seleccionado.getNombre() + "?")) {
            try {
                usuarioDAO.eliminar(seleccionado.getIdUsuario());
                cargarUsuarios();
                limpiarUsuario();
            } catch (SQLException e) {
                mostrarError("No se ha podido eliminar el usuario.\n" + e.getMessage());
            }
        }
    }

    @FXML
    private void limpiarUsuario() {
        txtNombreUsuario.clear();
        txtEmailUsuario.clear();
        txtPasswordUsuario.clear();
        cbRolUsuario.setValue("usuario");
        tablaUsuarios.getSelectionModel().clearSelection();
    }

    // Lee y valida el formulario. Devuelve null si hay algún error.
    private Usuario leerFormularioUsuario() {
        String nombre = txtNombreUsuario.getText().trim();
        String email = txtEmailUsuario.getText().trim();
        String password = txtPasswordUsuario.getText().trim();
        String rol = cbRolUsuario.getValue();
        Usuario usuario = null;

        if (nombre.isEmpty() || email.isEmpty() || password.isEmpty() || rol == null) {
            mostrarError("Rellena todos los campos del usuario.");
        } else if (!email.contains("@") || !email.contains(".")) {
            mostrarError("El email no es válido.");
        } else if (password.length() < 4) {
            mostrarError("La contraseña debe tener al menos 4 caracteres.");
        } else {
            usuario = new Usuario(0, nombre, email, password, rol);
        }
        return usuario;
    }

    // Crud de las pistas

    private void cargarPistas() {
        try {
            tablaPistas.setItems(FXCollections.observableArrayList(pistaDAO.listar()));
        } catch (SQLException e) {
            mostrarError("No se han podido cargar las pistas.\n" + e.getMessage());
        }
    }

    @FXML
    private void onAnadirPista() {
        Pista p = leerFormularioPista();

        if (p != null) {
            try {
                pistaDAO.insertar(p);
                cargarPistas();
                limpiarPista();
                mostrarInfo("Pista añadida correctamente.");
            } catch (SQLException e) {
                mostrarError("No se ha podido añadir la pista.\n" + e.getMessage());
            }
        }
    }

    @FXML
    private void onModificarPista() {
        Pista seleccionada = tablaPistas.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            mostrarError("Selecciona una pista de la tabla.");
        } else {
            Pista p = leerFormularioPista();

            if (p != null) {
                p.setIdPista(seleccionada.getIdPista());
                try {
                    pistaDAO.actualizar(p);
                    cargarPistas();
                    limpiarPista();
                    mostrarInfo("Pista modificada correctamente.");
                } catch (SQLException e) {
                    mostrarError("No se ha podido modificar la pista.\n" + e.getMessage());
                }
            }
        }
    }

    @FXML
    private void onEliminarPista() {
        Pista seleccionada = tablaPistas.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            mostrarError("Selecciona una pista de la tabla.");
        } else if (confirmar("¿Seguro que quieres eliminar la pista " + seleccionada.getNombre()
                + "?\nTambién se borrarán sus reservas.")) {
            try {
                pistaDAO.eliminar(seleccionada.getIdPista());
                cargarPistas();
                limpiarPista();
            } catch (SQLException e) {
                mostrarError("No se ha podido eliminar la pista.\n" + e.getMessage());
            }
        }
    }

    @FXML
    private void limpiarPista() {
        txtNombrePista.clear();
        txtTipoPista.clear();
        txtPrecioPista.clear();
        cbEstadoPista.setValue("DISPONIBLE");
        tablaPistas.getSelectionModel().clearSelection();
    }

    // Lee y valida el formulario. Devuelve null si hay algún error.
    private Pista leerFormularioPista() {
        String nombre = txtNombrePista.getText().trim();
        String tipo = txtTipoPista.getText().trim();
        String precioTexto = txtPrecioPista.getText().trim().replace(",", ".");
        String estado = cbEstadoPista.getValue();
        Pista pista = null;

        if (nombre.isEmpty() || tipo.isEmpty() || precioTexto.isEmpty() || estado == null) {
            mostrarError("Rellena todos los campos de la pista.");
        } else {
            try {
                double precio = Double.parseDouble(precioTexto);

                if (precio < 0) {
                    mostrarError("El precio no puede ser negativo.");
                } else {
                    pista = new Pista(0, nombre, estado, tipo, precio);
                }
            } catch (NumberFormatException e) {
                mostrarError("El precio debe ser un número (ej: 12.50).");
            }
        }
        return pista;
    }

    //OTROS

    @FXML
    private void onCerrarSesion() {
        try {
            FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
            Scene scene = new Scene(loader.load(), 380, 400);
            Stage stage = (Stage) tablaUsuarios.getScene().getWindow();
            stage.setTitle("Gestión de pádel");
            stage.setScene(scene);
            stage.centerOnScreen();
        } catch (IOException e) {
            mostrarError("Error al volver al login.");
        }
    }

    private void mostrarError(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR, mensaje);
        alert.setHeaderText(null);
        alert.showAndWait();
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
