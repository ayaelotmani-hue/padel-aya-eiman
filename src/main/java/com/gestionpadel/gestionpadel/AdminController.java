package com.gestionpadel.gestionpadel;

import dao.MantenimientoDAO;
import dao.PistaDAO;
import dao.ReservaDAO;
import dao.TipoPistaDAO;
import dao.UsuarioDAO;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import model.Mantenimiento;
import model.Pista;
import model.Reserva;
import model.TipoPista;
import model.Usuario;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 Panel del administrador: usuarios, pistas, reservas y mantenimiento.
 */
public class AdminController {

    // Cabecera
    @FXML private Label lblBienvenida;

    // Menú lateral y pestañas
    @FXML private ToggleGroup grupoMenu;
    @FXML private TabPane tabPanel;

    //Usuarios
    @FXML private TableView<Usuario> tablaUsuarios;
    @FXML private TableColumn<Usuario, String> colNombreUsuario;
    @FXML private TableColumn<Usuario, String> colEmailUsuario;
    @FXML private TableColumn<Usuario, String> colRolUsuario;

    @FXML private TextField txtNombreUsuario;
    @FXML private TextField txtEmailUsuario;
    @FXML private TextField txtPasswordUsuario;
    @FXML private ComboBox<String> cbRolUsuario;

    // las pistas
    @FXML private TableView<Pista> tablaPistas;
    @FXML private TableColumn<Pista, String> colNombrePista;
    @FXML private TableColumn<Pista, String> colTipoPista;
    @FXML private TableColumn<Pista, String> colEstadoPista;
    @FXML private TableColumn<Pista, Double> colPrecioPista;

    @FXML private TextField txtNombrePista;
    @FXML private ComboBox<TipoPista> cbTipoPista;
    @FXML private ComboBox<String> cbEstadoPista;

    // los tipos de pista
    @FXML private TableView<TipoPista> tablaTipos;
    @FXML private TableColumn<TipoPista, String> colNombreTipo;
    @FXML private TableColumn<TipoPista, String> colDescTipo;
    @FXML private TableColumn<TipoPista, Integer> colCapacidadTipo;
    @FXML private TableColumn<TipoPista, Double> colPrecioTipo;
    @FXML private TextField txtPrecioTipo;

    // las reservas
    @FXML private TableView<Reserva> tablaReservas;
    @FXML private TableColumn<Reserva, String> colUsuarioReserva;
    @FXML private TableColumn<Reserva, String> colPistaReserva;
    @FXML private TableColumn<Reserva, String> colFechaReserva;
    @FXML private TableColumn<Reserva, String> colHoraReserva;

    @FXML private ComboBox<Pista> cbPistaBloqueo;
    @FXML private DatePicker dpFechaBloqueo;
    @FXML private ComboBox<String> cbHoraBloqueo;

    // el mantenimiento
    @FXML private TableView<Mantenimiento> tablaMantenimientos;
    @FXML private TableColumn<Mantenimiento, String> colPistaMant;
    @FXML private TableColumn<Mantenimiento, String> colTipoMant;
    @FXML private TableColumn<Mantenimiento, String> colInicioMant;
    @FXML private TableColumn<Mantenimiento, String> colFinMant;

    @FXML private ComboBox<Pista> cbPistaMant;
    @FXML private TextField txtTipoMant;
    @FXML private DatePicker dpInicioMant;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final PistaDAO pistaDAO = new PistaDAO();
    private final ReservaDAO reservaDAO = new ReservaDAO();
    private final TipoPistaDAO tipoPistaDAO = new TipoPistaDAO();
    private final MantenimientoDAO mantenimientoDAO = new MantenimientoDAO();

    private Usuario admin; // el administrador que ha iniciado sesión

    // Se ejecuta automáticamente al cargar el FXML

    @FXML
    public void initialize() {

        // Si se cambia de pestaña, se marca el botón del menú que está en la misma posición
        tabPanel.getSelectionModel().selectedIndexProperty().addListener(
                (obs, vieja, nueva) -> grupoMenu.getToggles().get(nueva.intValue()).setSelected(true)
        );


        // Configurar las columnas de usuarios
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
                        cbTipoPista.setValue(buscarTipo(pista.getIdTipo()));
                        cbEstadoPista.setValue(pista.getEstado());
                    }
                }
        );

        // Configurar las columnas de tipos de pista
        colNombreTipo.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colDescTipo.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        colCapacidadTipo.setCellValueFactory(new PropertyValueFactory<>("capacidad"));
        colPrecioTipo.setCellValueFactory(new PropertyValueFactory<>("precio"));

        // Al seleccionar un tipo, poner su precio en la caja
        tablaTipos.getSelectionModel().selectedItemProperty().addListener(
                (obs, viejo, tipo) -> {
                    if (tipo != null) {
                        txtPrecioTipo.setText(String.valueOf(tipo.getPrecio()));
                    }
                }
        );

        // Configurar las columnas de reservas
        colUsuarioReserva.setCellValueFactory(new PropertyValueFactory<>("nombreUsuario"));
        colPistaReserva.setCellValueFactory(new PropertyValueFactory<>("nombrePista"));
        colFechaReserva.setCellValueFactory(new PropertyValueFactory<>("fechaTexto"));
        colHoraReserva.setCellValueFactory(new PropertyValueFactory<>("horario"));

        // Horas que se pueden bloquear: de 09:00 a 21:00
        for (int h = 9; h < 22; h++) {
            cbHoraBloqueo.getItems().add(LocalTime.of(h, 0).toString());
        }

        // Configurar las columnas de mantenimiento
        colPistaMant.setCellValueFactory(new PropertyValueFactory<>("nombrePista"));
        colTipoMant.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colInicioMant.setCellValueFactory(new PropertyValueFactory<>("inicioTexto"));
        colFinMant.setCellValueFactory(new PropertyValueFactory<>("finTexto"));

        // Mostrar los datos de MySQL en las tablas
        cargarUsuarios();
        cargarTipos();
        cargarPistas();
        cargarReservas();
        cargarMantenimientos();
    }

    // Un botón del menú lateral: abre la pestaña que está en su misma posición
    @FXML
    private void onMenu(javafx.event.ActionEvent evento) {
        ToggleButton boton = (ToggleButton) evento.getSource();
        boton.setSelected(true); // que no se desmarque si se pulsa dos veces
        int posicion = grupoMenu.getToggles().indexOf(boton);
        tabPanel.getSelectionModel().select(posicion);
    }

    public void setAdmin(Usuario admin) {
        this.admin = admin;
        lblBienvenida.setText("Administrador · " + admin.getNombre());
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
            mostrarError("No puedes eliminar tu propio usuario.");
        } else if (confirmar("¿Seguro que quieres eliminar a " + seleccionado.getNombre() + "?")) {
            try {
                usuarioDAO.eliminar(seleccionado.getIdUsuario());
                cargarUsuarios();
                cargarReservas(); // sus reservas también se borran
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
            List<Pista> pistas = pistaDAO.listar();
            tablaPistas.setItems(FXCollections.observableArrayList(pistas));

            // los desplegables de pistas de las otras pestañas también se actualizan
            cbPistaBloqueo.setItems(FXCollections.observableArrayList(pistas));
            cbPistaMant.setItems(FXCollections.observableArrayList(pistas));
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
                    cargarReservas();
                    cargarMantenimientos();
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
                cargarReservas();
                cargarMantenimientos();
                limpiarPista();
            } catch (SQLException e) {
                mostrarError("No se ha podido eliminar la pista.\n" + e.getMessage());
            }
        }
    }

    @FXML
    private void limpiarPista() {
        txtNombrePista.clear();
        cbTipoPista.setValue(null);
        cbEstadoPista.setValue("DISPONIBLE");
        tablaPistas.getSelectionModel().clearSelection();
    }

    // Lee y valida el formulario. Devuelve null si hay algún error.
    private Pista leerFormularioPista() {
        String nombre = txtNombrePista.getText().trim();
        TipoPista tipo = cbTipoPista.getValue();
        String estado = cbEstadoPista.getValue();
        Pista pista = null;

        if (nombre.isEmpty() || tipo == null || estado == null) {
            mostrarError("Rellena todos los campos de la pista.");
        } else {
            pista = new Pista(0, nombre, estado, tipo.getIdTipo());
        }
        return pista;
    }

    // Los tipos de pista

    private void cargarTipos() {
        try {
            List<TipoPista> tipos = tipoPistaDAO.listar();
            tablaTipos.setItems(FXCollections.observableArrayList(tipos));
            cbTipoPista.setItems(FXCollections.observableArrayList(tipos));
        } catch (SQLException e) {
            mostrarError("No se han podido cargar los tipos de pista.\n" + e.getMessage());
        }
    }

    // Busca en el desplegable el tipo que tiene ese id (para rellenar el formulario de pistas)
    private TipoPista buscarTipo(int idTipo) {
        TipoPista encontrado = null;
        for (TipoPista t : cbTipoPista.getItems()) {
            if (t.getIdTipo() == idTipo) {
                encontrado = t;
            }
        }
        return encontrado;
    }

    // Cambia el precio de un tipo: todas sus pistas pasan a costar eso
    @FXML
    private void onCambiarPrecioTipo() {
        TipoPista seleccionado = tablaTipos.getSelectionModel().getSelectedItem();
        String precioTexto = txtPrecioTipo.getText().trim().replace(",", ".");

        if (seleccionado == null) {
            mostrarError("Selecciona un tipo de la tabla.");
        } else if (precioTexto.isEmpty()) {
            mostrarError("Escribe el nuevo precio.");
        } else {
            try {
                double precio = Double.parseDouble(precioTexto);

                if (precio <= 0) {
                    mostrarError("El precio tiene que ser mayor que 0.");
                } else {
                    tipoPistaDAO.cambiarPrecio(seleccionado.getIdTipo(), precio);
                    cargarTipos();
                    cargarPistas(); // la columna Precio de las pistas también cambia
                    txtPrecioTipo.clear();
                    mostrarInfo("Precio de " + seleccionado.getNombre() + " cambiado a " + precio + " €.");
                }
            } catch (NumberFormatException e) {
                mostrarError("El precio debe ser un número (ej: 25 o 25.50).");
            } catch (SQLException e) {
                mostrarError("No se ha podido cambiar el precio.\n" + e.getMessage());
            }
        }
    }

    // Las reservas

    private void cargarReservas() {
        try {
            tablaReservas.setItems(FXCollections.observableArrayList(reservaDAO.listarTodas()));
        } catch (SQLException e) {
            mostrarError("No se han podido cargar las reservas.\n" + e.getMessage());
        }
    }

    @FXML
    private void onAnularReserva() {
        Reserva seleccionada = tablaReservas.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            mostrarError("Selecciona una reserva de la tabla.");
        } else if (confirmar("¿Seguro que quieres anular la reserva de " + seleccionada.getNombreUsuario()
                + " el " + seleccionada.getFechaTexto() + " a las " + seleccionada.getHoraInicio() + "?")) {
            try {
                reservaDAO.eliminar(seleccionada.getIdReserva());
                cargarReservas();
                mostrarInfo("Reserva anulada.");
            } catch (SQLException e) {
                mostrarError("No se ha podido anular la reserva.\n" + e.getMessage());
            }
        }
    }

    // Bloquear una hora = hacer una reserva a nombre del administrador.
    // Así esa pista ya no aparece libre para los usuarios a esa hora.
    @FXML
    private void onBloquearHora() {
        Pista pista = cbPistaBloqueo.getValue();
        LocalDate fecha = dpFechaBloqueo.getValue();
        String horaTexto = cbHoraBloqueo.getValue();

        if (pista == null || fecha == null || horaTexto == null) {
            mostrarError("Elige la pista, la fecha y la hora que quieres bloquear.");
        } else if (fecha.isBefore(LocalDate.now())) {
            mostrarError("No puedes bloquear una fecha pasada.");
        } else {
            LocalTime hora = LocalTime.parse(horaTexto);
            try {
                if (reservaDAO.estaLibre(pista.getIdPista(), fecha, hora)) {
                    Reserva bloqueo = new Reserva(0, fecha, hora, hora.plusHours(1),
                            admin.getIdUsuario(), pista.getIdPista());
                    reservaDAO.insertar(bloqueo);
                    cargarReservas();
                    mostrarInfo("Hora bloqueada: " + pista.getNombre() + " a las " + horaTexto + ".");
                } else {
                    mostrarError("Esa pista ya está reservada a esa hora.");
                }
            } catch (SQLException e) {
                mostrarError("No se ha podido bloquear la hora.\n" + e.getMessage());
            }
        }
    }

    // El mantenimiento

    private void cargarMantenimientos() {
        try {
            tablaMantenimientos.setItems(FXCollections.observableArrayList(mantenimientoDAO.listar()));
        } catch (SQLException e) {
            mostrarError("No se han podido cargar los mantenimientos.\n" + e.getMessage());
        }
    }

    // Empieza un mantenimiento y pone la pista en MANTENIMIENTO (ya no se puede reservar)
    @FXML
    private void onEmpezarMantenimiento() {
        Pista pista = cbPistaMant.getValue();
        String trabajo = txtTipoMant.getText().trim();
        LocalDate inicio = dpInicioMant.getValue();

        if (pista == null || trabajo.isEmpty() || inicio == null) {
            mostrarError("Elige la pista, escribe el trabajo y la fecha de inicio.");
        } else {
            try {
                mantenimientoDAO.insertar(new Mantenimiento(0, trabajo, inicio, null, pista.getIdPista()));
                pistaDAO.cambiarEstado(pista.getIdPista(), "MANTENIMIENTO");
                cargarMantenimientos();
                cargarPistas();
                txtTipoMant.clear();
                mostrarInfo("La pista " + pista.getNombre() + " está ahora en mantenimiento.");
            } catch (SQLException e) {
                mostrarError("No se ha podido guardar el mantenimiento.\n" + e.getMessage());
            }
        }
    }

    // Termina el mantenimiento seleccionado y la pista vuelve a estar DISPONIBLE
    @FXML
    private void onFinalizarMantenimiento() {
        Mantenimiento seleccionado = tablaMantenimientos.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarError("Selecciona un mantenimiento de la tabla.");
        } else if (seleccionado.getFechaFin() != null) {
            mostrarError("Este mantenimiento ya está finalizado.");
        } else {
            try {
                mantenimientoDAO.finalizar(seleccionado.getIdMantenimiento(), LocalDate.now());
                pistaDAO.cambiarEstado(seleccionado.getIdPista(), "DISPONIBLE");
                cargarMantenimientos();
                cargarPistas();
                mostrarInfo("Mantenimiento finalizado. La pista vuelve a estar disponible.");
            } catch (SQLException e) {
                mostrarError("No se ha podido finalizar el mantenimiento.\n" + e.getMessage());
            }
        }
    }

    //OTROS

    @FXML
    private void onCerrarSesion() {
        try {
            FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
            Scene scene = new Scene(loader.load(), 900, 560);
            Stage stage = (Stage) tablaUsuarios.getScene().getWindow();
            stage.setTitle("PadelHub");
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
