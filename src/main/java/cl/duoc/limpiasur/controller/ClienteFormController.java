package cl.duoc.limpiasur.controller;

import cl.duoc.limpiasur.model.Cliente;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ClienteFormController {

    @FXML private Label lblTitulo;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private Label lblError;

    private int idEdicion = 0;
    private Cliente clienteResultado;

    public void cargarCliente(Cliente cliente) {
        if (cliente != null) {
            this.idEdicion = cliente.getId();
            lblTitulo.setText("Editar cliente");
            txtRut.setText(cliente.getRut());
            txtNombre.setText(cliente.getNombreCompleto());
            txtTelefono.setText(cliente.getTelefono());
        }
    }

    public Cliente getClienteResultado() {
        return clienteResultado;
    }

    @FXML
    private void onGuardar() {
        try {
            Cliente cliente = new Cliente(
                    txtRut.getText(),
                    txtNombre.getText(),
                    txtTelefono.getText()
            );
            if (idEdicion > 0) {
                cliente.setId(idEdicion);
            }
            this.clienteResultado = cliente;
            cerrarVentana();
        } catch (IllegalArgumentException e) {
            lblError.setText(e.getMessage());
            lblError.setManaged(true);
            lblError.setVisible(true);
        }
    }

    @FXML
    private void onCancelar() {
        this.clienteResultado = null;
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtRut.getScene().getWindow();
        stage.close();
    }
}