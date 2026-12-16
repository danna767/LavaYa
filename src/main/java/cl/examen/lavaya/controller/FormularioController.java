package cl.examen.lavaya.controller;

import cl.examen.lavaya.dao.ClienteDAO;
import cl.examen.lavaya.dao.ClienteMysqlDAO;
import cl.examen.lavaya.dao.EncargoDAO;
import cl.examen.lavaya.dao.EncargoMysqlDAO;
import cl.examen.lavaya.dao.PersistenciaException;
import cl.examen.lavaya.model.Cliente;
import cl.examen.lavaya.model.Encargo;
import cl.examen.lavaya.model.EncargoCalzado;
import cl.examen.lavaya.model.EncargoRopa;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class FormularioController {

    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private TextField txtDescripcion;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private CheckBox chkClienteNuevo;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtPeso;
    @FXML private CheckBox chkPlanchado;
    @FXML private ComboBox<String> cmbMaterial;
    @FXML private TextField txtPares;
    @FXML private Label lblError;
    @FXML private Button btnGuardar;

    private ObservableList<Encargo> encargos;
    private ObservableList<Cliente> clientes;
    private Encargo enEdicion;
    private String mensaje;

    private final EncargoDAO encargoDAO = new EncargoMysqlDAO();
    private final ClienteDAO clienteDAO = new ClienteMysqlDAO();

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(EncargoRopa.TIPO, EncargoCalzado.TIPO));
        cmbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        cmbMaterial.setItems(FXCollections.observableArrayList(EncargoCalzado.MATERIALES));

        cmbEstado.setItems(FXCollections.observableArrayList(Encargo.ESTADOS));
        cmbEstado.setValue(Encargo.RECIBIDO);
        cmbEstado.setDisable(true);

        chkClienteNuevo.selectedProperty().addListener((obs, anterior, actual) -> actualizarCamposCliente());

        actualizarCamposPorTipo();
        actualizarCamposCliente();
    }

    public void setDatos(ObservableList<Encargo> encargos, ObservableList<Cliente> clientes, Encargo aEditar) {
        this.encargos = encargos;
        this.clientes = clientes;
        this.enEdicion = aEditar;
        cmbCliente.setItems(clientes);

        if (aEditar != null) {
            cargarEncargo(aEditar);
        }
    }

    public String getMensaje() {
        return mensaje;
    }

    @FXML
    private void onGuardar() {
        try {
            Cliente cliente = obtenerCliente();
            Encargo encargo = crearDesdeFormulario(cliente);
            validarLimiteCliente(encargo);
            validarCapacidad(encargo);

            if (enEdicion == null && existeCodigo(encargo.getCodigo())) {
                throw new IllegalArgumentException("Código: ya existe un encargo con el código " + encargo.getCodigo() + ".");
            }

            if (chkClienteNuevo.isSelected()) {
                clienteDAO.insertar(cliente);
                clientes.add(cliente);
                chkClienteNuevo.setSelected(false);
                cmbCliente.setValue(cliente);
            }

            if (enEdicion == null) {
                encargoDAO.insertar(encargo);
                encargos.add(encargo);
                mensaje = encargo.getCodigo() + " (" + encargo.getTipo() + ") registrado.";
            } else {
                encargoDAO.actualizar(encargo);
                int posicion = encargos.indexOf(enEdicion);
                encargos.set(posicion, encargo);
                mensaje = encargo.getCodigo() + " (" + encargo.getTipo() + ") actualizado.";
            }
            cerrar();
        } catch (IllegalArgumentException | PersistenciaException e) {
            lblError.setText(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        mensaje = null;
        cerrar();
    }

    private void cargarEncargo(Encargo e) {
        cmbTipo.setValue(e.getTipo());
        cmbTipo.setDisable(true);
        txtCodigo.setText(e.getCodigo());
        txtCodigo.setDisable(true);
        txtDescripcion.setText(e.getDescripcion());
        ObservableList<String> permitidos = FXCollections.observableArrayList(e.getEstado());
        String siguiente = Encargo.siguienteEstado(e.getEstado());
        if (siguiente != null) {
            permitidos.add(siguiente);
        }
        cmbEstado.setItems(permitidos);
        cmbEstado.setValue(e.getEstado());
        cmbEstado.setDisable(false);
        cmbCliente.setValue(e.getCliente());

        if (e instanceof EncargoRopa ropa) {
            txtPeso.setText(String.valueOf(ropa.getPeso()));
            chkPlanchado.setSelected(ropa.isPlanchado());
        } else if (e instanceof EncargoCalzado calzado) {
            cmbMaterial.setValue(calzado.getMaterial());
            txtPares.setText(String.valueOf(calzado.getPares()));
        }
        btnGuardar.setText("Guardar cambios");
    }

    private Cliente obtenerCliente() {
        if (chkClienteNuevo.isSelected()) {
            Cliente nuevo = new Cliente(txtRut.getText(), txtNombre.getText(), txtTelefono.getText());
            for (Cliente existente : clientes) {
                if (existente.getRut().equals(nuevo.getRut())) {
                    throw new IllegalArgumentException("RUT: ese cliente ya está registrado, selecciónalo de la lista.");
                }
            }
            return nuevo;
        }
        Cliente elegido = cmbCliente.getValue();
        if (elegido == null) {
            throw new IllegalArgumentException("Cliente: selecciona un cliente o marca 'Registrar cliente nuevo'.");
        }
        return elegido;
    }

    private Encargo crearDesdeFormulario(Cliente cliente) {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Tipo: debe seleccionar Ropa o Calzado.");
        }

        String codigo = (enEdicion != null) ? enEdicion.getCodigo() : txtCodigo.getText();
        String descripcion = txtDescripcion.getText();
        Encargo encargo;

        if (EncargoRopa.TIPO.equals(tipo)) {
            int peso = leerEntero(txtPeso, "Peso: debe ser un número entero entre 1 y 20 kg.");
            encargo = new EncargoRopa(codigo, descripcion, cliente, chkPlanchado.isSelected(), peso);
        } else {
            String material = cmbMaterial.getValue();
            if (material == null) {
                throw new IllegalArgumentException("Material: debe seleccionar Tela, Cuero o Gamuza.");
            }
            int pares = leerEntero(txtPares, "Pares: debe ser un número entero entre 1 y 5.");
            encargo = new EncargoCalzado(codigo, descripcion, cliente, material, pares);
        }

        String estadoElegido = cmbEstado.getValue();
        if (enEdicion != null) {
            enEdicion.validarCambioDeEstado(estadoElegido);
        }
        encargo.setEstado(estadoElegido);
        return encargo;
    }

    private void validarLimiteCliente(Encargo nuevo) {
        int existentes = 0;
        for (Encargo e : encargos) {
            if (e == enEdicion) {
                continue;
            }
            if (e.getCliente().getRut().equals(nuevo.getCliente().getRut())) {
                existentes++;
            }
        }

        if (existentes >= Encargo.LIMITE_POR_CLIENTE) {
            throw new IllegalArgumentException("Límite por cliente: " + nuevo.getCliente().getNombre()
                    + " ya tiene " + existentes + " encargos (máximo " + Encargo.LIMITE_POR_CLIENTE + ").");
        }
    }

    private void validarCapacidad(Encargo nuevo) {

        if (Encargo.RETIRADO.equals(nuevo.getEstado())) {
            return;
        }

        int capacidad = (nuevo instanceof EncargoRopa) ? EncargoRopa.CAPACIDAD : EncargoCalzado.CAPACIDAD;

        int activos = 0;
        for (Encargo e : encargos) {
            if (e == enEdicion) {
                continue;
            }
            if (e.getTipo().equals(nuevo.getTipo()) && !Encargo.RETIRADO.equals(e.getEstado())) {
                activos++;
            }
        }

        if (activos >= capacidad) {
            throw new IllegalArgumentException("Capacidad: ya hay " + activos + " encargos de "
                    + nuevo.getTipo().toLowerCase() + " sin retirar (máximo " + capacidad
                    + "). Marca alguno como Retirado antes de registrar otro.");
        }
    }

    private boolean existeCodigo(String codigo) {
        for (Encargo e : encargos) {
            if (e.getCodigo().equals(codigo)) {
                return true;
            }
        }
        return false;
    }

    private int leerEntero(TextField campo, String mensajeError) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esRopa = EncargoRopa.TIPO.equals(cmbTipo.getValue());
        boolean esCalzado = EncargoCalzado.TIPO.equals(cmbTipo.getValue());

        txtPeso.setDisable(!esRopa);
        chkPlanchado.setDisable(!esRopa);
        cmbMaterial.setDisable(!esCalzado);
        txtPares.setDisable(!esCalzado);
    }

    private void actualizarCamposCliente() {
        boolean nuevo = chkClienteNuevo.isSelected();
        cmbCliente.setDisable(nuevo);
        txtRut.setDisable(!nuevo);
        txtNombre.setDisable(!nuevo);
        txtTelefono.setDisable(!nuevo);
    }

    private void cerrar() {
        Stage ventana = (Stage) btnGuardar.getScene().getWindow();
        ventana.close();
    }
}