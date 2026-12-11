package cl.duoc.limpiasur.controller;

import cl.duoc.limpiasur.dao.ClienteDAOImpl;
import cl.duoc.limpiasur.dao.PersistenciaException;
import cl.duoc.limpiasur.dao.PrendaDAOImpl;
import cl.duoc.limpiasur.model.Cliente;
import cl.duoc.limpiasur.model.EstadoPrenda;
import cl.duoc.limpiasur.model.Prenda;
import cl.duoc.limpiasur.model.PrendaCotidiana;
import cl.duoc.limpiasur.model.PrendaDelicada;
import cl.duoc.limpiasur.model.RopaCamaHogar;
import cl.duoc.limpiasur.repository.ClienteRepository;
import cl.duoc.limpiasur.repository.PrendaRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

import java.util.List;
import java.util.Locale;

public class MainController {

    private final ClienteRepository clienteRepository = new ClienteRepository(new ClienteDAOImpl());
    private final PrendaRepository prendaRepository = new PrendaRepository(new PrendaDAOImpl());

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    // --- Controles de Prendas ---
    @FXML private ComboBox<String> cbTipo;
    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private TextField txtTicket;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtColor;
    @FXML private TextField txtPeso;
    @FXML private TextField txtUrgencia;

    @FXML private ComboBox<String> cbTipoTela;
    @FXML private TextField txtManchas;

    @FXML private ComboBox<String> cbTamano;
    @FXML private CheckBox chkDesmanchado;

    @FXML private ComboBox<String> cbTipoCuidado;
    @FXML private ComboBox<String> cbFragilidad;

    @FXML private Button btnRegistrarPrenda;
    @FXML private Button btnCancelarPrenda;

    @FXML private TextField txtBuscarPrenda;
    @FXML private ComboBox<String> cbFiltroEstado;

    @FXML private TableView<Prenda> tablaPrendas;
    @FXML private TableColumn<Prenda, Integer> colPrendaId;
    @FXML private TableColumn<Prenda, String> colTicket;
    @FXML private TableColumn<Prenda, String> colCliente;
    @FXML private TableColumn<Prenda, String> colTipo;
    @FXML private TableColumn<Prenda, String> colDescripcion;
    @FXML private TableColumn<Prenda, Double> colPeso;
    @FXML private TableColumn<Prenda, String> colUrgencia;
    @FXML private TableColumn<Prenda, String> colEstado;
    @FXML private TableColumn<Prenda, String> colCosto;

    // --- Controles de Clientes ---
    @FXML private TextField txtRut;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefono;
    @FXML private Button btnRegistrarCliente;
    @FXML private Button btnCancelarCliente;

    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Cliente, Integer> colClienteId;
    @FXML private TableColumn<Cliente, String> colRut;
    @FXML private TableColumn<Cliente, String> colNombreCliente;
    @FXML private TableColumn<Cliente, String> colTelefono;

    @FXML private Label lblMensaje;

    private final ObservableList<Prenda> listaPrendas = FXCollections.observableArrayList();
    private FilteredList<Prenda> prendasFiltradas;

    private Prenda prendaEnEdicion;
    private Cliente clienteEnEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(
                PrendaCotidiana.TIPO,
                RopaCamaHogar.TIPO,
                PrendaDelicada.TIPO
        ));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        cbTipoTela.setItems(FXCollections.observableArrayList(PrendaCotidiana.TELAS_VALIDAS));
        cbTamano.setItems(FXCollections.observableArrayList(RopaCamaHogar.TAMANOS_VALIDOS));
        cbTipoCuidado.setItems(FXCollections.observableArrayList(PrendaDelicada.CUIDADOS_VALIDOS));
        cbFragilidad.setItems(FXCollections.observableArrayList(PrendaDelicada.FRAGILIDADES_VALIDAS));

        // Columnas de tabla de prendas
        colPrendaId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colTicket.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigoTicket()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getNombreCompleto()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colDescripcion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescripcion()));
        colPeso.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getPeso()));
        colUrgencia.setCellValueFactory(c -> new SimpleStringProperty(formatearUrgencia(c.getValue())));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().getEtiqueta()));
        colCosto.setCellValueFactory(c ->
                new SimpleStringProperty(formatearCosto(c.getValue().calcularCostoEstimado())));
        tablaPrendas.setPlaceholder(new Label("No hay órdenes de servicio que coincidan con el filtro."));

        // Filtrado dinámico en tiempo real con FilteredList + SortedList
        prendasFiltradas = new FilteredList<>(listaPrendas, p -> true);
        SortedList<Prenda> prendasOrdenadas = new SortedList<>(prendasFiltradas);
        prendasOrdenadas.comparatorProperty().bind(tablaPrendas.comparatorProperty());
        tablaPrendas.setItems(prendasOrdenadas);

        cbFiltroEstado.getItems().add("Todos");
        for (EstadoPrenda estado : EstadoPrenda.values()) {
            cbFiltroEstado.getItems().add(estado.getEtiqueta());
        }
        cbFiltroEstado.setValue("Todos");

        txtBuscarPrenda.textProperty().addListener((obs, anterior, actual) -> aplicarFiltroPrendas());
        cbFiltroEstado.valueProperty().addListener((obs, anterior, actual) -> aplicarFiltroPrendas());

        // Columnas de tabla de clientes
        colClienteId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRut()));
        colNombreCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreCompleto()));
        colTelefono.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelefono()));
        tablaClientes.setPlaceholder(new Label("No hay clientes registrados. Crea un cliente primero."));

        limpiarFormularioPrenda();
        limpiarFormularioCliente();
        cargarClientes();
        cargarPrendas();
    }

    // --------------------------------------------------------- acciones prendas

    @FXML
    private void onLimpiarFiltroPrendas() {
        txtBuscarPrenda.clear();
        cbFiltroEstado.setValue("Todos");
    }

    private void aplicarFiltroPrendas() {
        String texto = txtBuscarPrenda.getText() == null
                ? ""
                : txtBuscarPrenda.getText().trim().toLowerCase(LOCALE_CL);
        String estadoSeleccionado = cbFiltroEstado.getValue();

        prendasFiltradas.setPredicate(prenda -> {
            boolean coincideEstado = estadoSeleccionado == null
                    || "Todos".equals(estadoSeleccionado)
                    || prenda.getEstado().getEtiqueta().equalsIgnoreCase(estadoSeleccionado);

            if (!coincideEstado) {
                return false;
            }
            if (texto.isEmpty()) {
                return true;
            }
            return contieneTexto(prenda.getCodigoTicket(), texto)
                    || contieneTexto(prenda.getCliente().getNombreCompleto(), texto)
                    || contieneTexto(prenda.getDescripcion(), texto)
                    || contieneTexto(prenda.getTipo(), texto);
        });
    }

    private boolean contieneTexto(String valor, String busqueda) {
        return valor != null && valor.toLowerCase(LOCALE_CL).contains(busqueda);
    }

    @FXML
    private void onRegistrarPrenda() {
        Prenda prenda;
        try {
            prenda = crearPrendaDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (prendaEnEdicion == null) {
                prendaRepository.insertar(prenda);
                cargarPrendas();
                limpiarFormularioPrenda();
                mostrarExito("Orden " + prenda.getCodigoTicket() + " registrada correctamente.");
            } else {
                prenda.setId(prendaEnEdicion.getId());
                prenda.setEstado(prendaEnEdicion.getEstado());
                prendaRepository.actualizar(prenda);                cargarPrendas();
                limpiarFormularioPrenda();
                mostrarExito("Orden " + prenda.getCodigoTicket() + " actualizada correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditarPrenda() {
        Prenda seleccionada = tablaPrendas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una orden de la tabla para editar.");
            return;
        }

        prendaEnEdicion = seleccionada;
        cbTipo.setValue(seleccionada.getTipo());
        cbTipo.setDisable(true);
        cbCliente.setValue(seleccionada.getCliente());
        txtTicket.setText(seleccionada.getCodigoTicket());
        txtDescripcion.setText(seleccionada.getDescripcion());
        txtColor.setText(seleccionada.getColorPrincipal());
        txtPeso.setText(String.valueOf(seleccionada.getPeso()));
        txtUrgencia.setText(String.valueOf(seleccionada.getUrgenciaDias()));

        if (seleccionada instanceof PrendaCotidiana cotidiana) {
            cbTipoTela.setValue(cotidiana.getTipoTela());
            txtManchas.setText(String.valueOf(cotidiana.getCantidadManchas()));
        } else if (seleccionada instanceof RopaCamaHogar camaHogar) {
            cbTamano.setValue(camaHogar.getTamano());
            chkDesmanchado.setSelected(camaHogar.isDesmanchadoProfundo());
        } else if (seleccionada instanceof PrendaDelicada delicada) {
            cbTipoCuidado.setValue(delicada.getTipoCuidado());
            cbFragilidad.setValue(delicada.getNivelFragilidad());
        }

        btnRegistrarPrenda.setText("Guardar cambios");
        btnCancelarPrenda.setDisable(false);
        txtDescripcion.requestFocus();
        mostrarInfo("Editando orden " + seleccionada.getCodigoTicket()
                + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelarPrenda() {
        limpiarFormularioPrenda();
        mostrarInfo("Edición de orden cancelada.");
    }

    @FXML
    private void onAvanzarEstado() {
        if (prendaEnEdicion != null) {
            mostrarError("Guarda o cancela la edición antes de avanzar el estado.");
            return;
        }
        Prenda seleccionada = tablaPrendas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una orden de la tabla para avanzar su estado.");
            return;
        }
        if (!seleccionada.getEstado().puedeAvanzar()) {
            mostrarInfo("La orden " + seleccionada.getCodigoTicket() + " ya se encuentra Entregada.");
            return;
        }

        EstadoPrenda nuevoEstado = seleccionada.getEstado().siguiente();
        try {
            prendaRepository.actualizarEstado(seleccionada.getId(), nuevoEstado);            cargarPrendas();
            mostrarExito("Orden " + seleccionada.getCodigoTicket()
                    + " actualizada al estado: " + nuevoEstado.getEtiqueta() + ".");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEliminarPrenda() {
        Prenda seleccionada = tablaPrendas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una orden de la tabla para eliminar.");
            return;
        }
        try {
            prendaRepository.eliminar(seleccionada.getId());
            if (prendaEnEdicion != null && prendaEnEdicion.getId() == seleccionada.getId()) {
                limpiarFormularioPrenda();
            }
            cargarPrendas();
            mostrarExito("Orden " + seleccionada.getCodigoTicket() + " eliminada correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // -------------------------------------------------------- acciones clientes

    @FXML
    private void onRegistrarCliente() {
        Cliente cliente;
        try {
            cliente = new Cliente(
                    txtRut.getText(),
                    txtNombreCliente.getText(),
                    txtTelefono.getText()
            );
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (clienteEnEdicion == null) {
                clienteRepository.insertar(cliente);
                cargarClientes();
                limpiarFormularioCliente();
                mostrarExito("Cliente " + cliente.getNombreCompleto() + " registrado correctamente.");
            } else {
                cliente.setId(clienteEnEdicion.getId());
                clienteRepository.actualizar(cliente);
                cargarClientes();
                cargarPrendas();
                limpiarFormularioCliente();
                mostrarExito("Cliente " + cliente.getNombreCompleto() + " actualizado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditarCliente() {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un cliente de la tabla para editar.");
            return;
        }

        clienteEnEdicion = seleccionado;
        txtRut.setText(seleccionado.getRut());
        txtNombreCliente.setText(seleccionado.getNombreCompleto());
        txtTelefono.setText(seleccionado.getTelefono());
        btnRegistrarCliente.setText("Guardar cambios");
        btnCancelarCliente.setDisable(false);
        txtNombreCliente.requestFocus();
        mostrarInfo("Editando al cliente " + seleccionado.getNombreCompleto()
                + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelarCliente() {
        limpiarFormularioCliente();
        mostrarInfo("Edición de cliente cancelada.");
    }

    @FXML
    private void onEliminarCliente() {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un cliente de la tabla para eliminar.");
            return;
        }
        try {
            clienteRepository.eliminar(seleccionado.getId());
            if (clienteEnEdicion != null && clienteEnEdicion.getId() == seleccionado.getId()) {
                limpiarFormularioCliente();
            }
            cargarClientes();
            mostrarExito("Cliente " + seleccionado.getNombreCompleto() + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }
    @FXML
    private void onNuevoClienteModal() {
        Cliente resultado = abrirModalCliente(null);
        if (resultado == null) {
            return;
        }
        try {
            clienteRepository.insertar(resultado);
            cargarClientes();
            mostrarExito("Cliente " + resultado.getNombreCompleto() + " registrado desde ventana modal.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditarClienteModal() {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un cliente de la tabla para editar en ventana.");
            return;
        }
        Cliente resultado = abrirModalCliente(seleccionado);
        if (resultado == null) {
            return;
        }
        try {
            clienteRepository.actualizar(resultado);
            cargarClientes();
            cargarPrendas();
            mostrarExito("Cliente " + resultado.getNombreCompleto() + " actualizado desde ventana modal.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private Cliente abrirModalCliente(Cliente clienteInicial) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/cl/duoc/limpiasur/view/cliente-form-view.fxml"));
            Parent root = loader.load();

            ClienteFormController controller = loader.getController();
            controller.cargarCliente(clienteInicial);

            Stage modal = new Stage();
            modal.setTitle(clienteInicial == null ? "Nuevo cliente — LimpiaSur" : "Editar cliente — LimpiaSur");
            modal.initModality(Modality.WINDOW_MODAL);
            modal.initOwner(tablaClientes.getScene().getWindow());
            modal.setResizable(false);
            modal.setScene(new Scene(root));
            modal.showAndWait();

            return controller.getClienteResultado();
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario de cliente: " + e.getMessage());
            return null;
        }
    }

    // ------------------------------------------------------------------- apoyo

    private void cargarClientes() {
        try {
            List<Cliente> clientes = clienteRepository.obtenerTodos();
            tablaClientes.setItems(FXCollections.observableArrayList(clientes));
            cbCliente.setItems(FXCollections.observableArrayList(clientes));
        } catch (PersistenciaException e) {
            tablaClientes.getItems().clear();
            cbCliente.getItems().clear();
            mostrarError("Error al leer clientes: " + e.getMessage());
        }
    }

    private void cargarPrendas() {
        try {
            listaPrendas.setAll(prendaRepository.obtenerTodos());
            aplicarFiltroPrendas();
        } catch (PersistenciaException e) {
            listaPrendas.clear();
            mostrarError("Error al leer órdenes: " + e.getMessage());
        }
    }

    private Prenda crearPrendaDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de prenda.");
        }
        Cliente cliente = cbCliente.getValue();
        if (cliente == null) {
            throw new IllegalArgumentException("Selecciona un cliente (si no hay, regístralo en la pestaña Clientes).");
        }

        String ticket = txtTicket.getText();
        String descripcion = txtDescripcion.getText();
        String color = txtColor.getText();
        double peso = leerDecimal(txtPeso.getText(), "Peso: debe ser un número válido (ej: 3.5).");
        int urgencia = leerEntero(txtUrgencia.getText(), "Urgencia: debe ser un número entero entre 1 y 15.");

        if (PrendaCotidiana.TIPO.equals(tipo)) {
            int manchas = leerEntero(txtManchas.getText(), "Manchas difíciles: debe ser un número entero entre 0 y 10.");
            return new PrendaCotidiana(ticket, cliente, descripcion, color, peso, urgencia,
                    cbTipoTela.getValue(), manchas);
        }
        if (RopaCamaHogar.TIPO.equals(tipo)) {
            return new RopaCamaHogar(ticket, cliente, descripcion, color, peso, urgencia,
                    cbTamano.getValue(), chkDesmanchado.isSelected());
        }
        return new PrendaDelicada(ticket, cliente, descripcion, color, peso, urgencia,
                cbTipoCuidado.getValue(), cbFragilidad.getValue());
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double leerDecimal(String texto, String mensajeError) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        String tipo = cbTipo.getValue();
        boolean esCotidiana = PrendaCotidiana.TIPO.equals(tipo);
        boolean esCamaHogar = RopaCamaHogar.TIPO.equals(tipo);
        boolean esDelicada = PrendaDelicada.TIPO.equals(tipo);

        cbTipoTela.setDisable(!esCotidiana);
        txtManchas.setDisable(!esCotidiana);

        cbTamano.setDisable(!esCamaHogar);
        chkDesmanchado.setDisable(!esCamaHogar);

        cbTipoCuidado.setDisable(!esDelicada);
        cbFragilidad.setDisable(!esDelicada);
    }

    private void limpiarFormularioPrenda() {
        prendaEnEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        cbCliente.setValue(null);
        txtTicket.clear();
        txtDescripcion.clear();
        txtColor.clear();
        txtPeso.clear();
        txtUrgencia.clear();
        cbTipoTela.setValue(null);
        txtManchas.clear();
        cbTamano.setValue(null);
        chkDesmanchado.setSelected(false);
        cbTipoCuidado.setValue(null);
        cbFragilidad.setValue(null);
        btnRegistrarPrenda.setText("Registrar");
        btnCancelarPrenda.setDisable(true);
        actualizarCamposPorTipo();
        tablaPrendas.getSelectionModel().clearSelection();
    }

    private void limpiarFormularioCliente() {
        clienteEnEdicion = null;
        txtRut.clear();
        txtNombreCliente.clear();
        txtTelefono.clear();
        btnRegistrarCliente.setText("Registrar");
        btnCancelarCliente.setDisable(true);
        tablaClientes.getSelectionModel().clearSelection();
    }

    private String formatearUrgencia(Prenda prenda) {
        String sufijo = prenda.esEntregaExpress() ? " (Express)" : "";
        return prenda.getUrgenciaDias() + " d" + sufijo;
    }

    private String formatearCosto(double costo) {
        return String.format(LOCALE_CL, "$%,.0f", costo);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}