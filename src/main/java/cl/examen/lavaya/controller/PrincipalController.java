package cl.examen.lavaya.controller;

import cl.examen.lavaya.Main;
import cl.examen.lavaya.dao.ClienteDAO;
import cl.examen.lavaya.dao.ClienteMysqlDAO;
import cl.examen.lavaya.dao.EncargoDAO;
import cl.examen.lavaya.dao.EncargoMysqlDAO;
import cl.examen.lavaya.dao.PersistenciaException;
import cl.examen.lavaya.model.Cliente;
import cl.examen.lavaya.model.Desinfectable;
import cl.examen.lavaya.model.Encargo;
import cl.examen.lavaya.model.EncargoCalzado;
import cl.examen.lavaya.model.EncargoRopa;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Locale;
import java.util.Optional;

public class PrincipalController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<Encargo> tblEncargos;
    @FXML private TableColumn<Encargo, String> colCodigo;
    @FXML private TableColumn<Encargo, String> colTipo;
    @FXML private TableColumn<Encargo, String> colCliente;
    @FXML private TableColumn<Encargo, String> colEstado;
    @FXML private TableColumn<Encargo, String> colPrecio;
    @FXML private TableColumn<Encargo, String> colDesinfeccion;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private Label lblCantidad;
    @FXML private Label lblTotal;
    @FXML private Label lblMensaje;

    private final ObservableList<Encargo> encargos = FXCollections.observableArrayList();
    private final ObservableList<Cliente> clientes = FXCollections.observableArrayList();

    private final EncargoDAO encargoDAO = new EncargoMysqlDAO();
    private final ClienteDAO clienteDAO = new ClienteMysqlDAO();

    private FilteredList<Encargo> filtrados;
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final String TODOS = "Todos";

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().toString()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colPrecio.setCellValueFactory(c -> {
            Encargo encargo = c.getValue();
            int cantidad = Encargo.contarPorCliente(encargos, encargo.getCliente().getRut());
            return new SimpleStringProperty(
                    String.format(LOCALE_CL, "$%,.0f", encargo.calcularPrecioFinal(cantidad)));
        });

        colDesinfeccion.setCellValueFactory(c -> {
            Encargo e = c.getValue();
            int cantidad = Encargo.contarPorCliente(encargos, e.getCliente().getRut());
            return new SimpleStringProperty(
                    String.format(LOCALE_CL, "$%,.0f", calcularDesinfeccionFinal(e, cantidad)));
        });

        filtrados = new FilteredList<>(encargos, e -> true);
        tblEncargos.setItems(filtrados);
        tblEncargos.setPlaceholder(new Label("No hay encargos registrados."));
        tblEncargos.setRowFactory(tabla -> new TableRow<>() {
            @Override
            protected void updateItem(Encargo encargo, boolean vacia) {
                super.updateItem(encargo, vacia);
                getStyleClass().removeAll("fila-recibido", "fila-listo", "fila-retirado");
                if (!vacia && encargo != null) {
                    switch (encargo.getEstado()) {
                        case Encargo.RECIBIDO -> getStyleClass().add("fila-recibido");
                        case Encargo.LISTO -> getStyleClass().add("fila-listo");
                        case Encargo.RETIRADO -> getStyleClass().add("fila-retirado");
                    }
                }
            }
        });

        txtBuscar.textProperty().addListener((obs, anterior, actual) -> aplicarFiltro());
        cmbFiltroTipo.setItems(FXCollections.observableArrayList(TODOS, EncargoRopa.TIPO, EncargoCalzado.TIPO));
        cmbFiltroTipo.setValue(TODOS);
        cmbFiltroTipo.valueProperty().addListener((obs, anterior, actual) -> aplicarFiltro());
        filtrados.addListener((ListChangeListener<Encargo>) cambio -> actualizarIndicadores());
        actualizarIndicadores();
        cargarDatos();
    }

    private void cargarDatos() {
        try {
            clientes.setAll(clienteDAO.obtenerTodos());
            encargos.setAll(encargoDAO.obtenerTodos());
        } catch (PersistenciaException e) {
            lblMensaje.setText(e.getMessage());
        }
    }

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Encargo seleccionado = tblEncargos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblMensaje.setText("Selecciona un encargo de la tabla para editar.");
            return;
        }
        if (seleccionado.estaEnUltimoEstado()) {
            lblMensaje.setText(seleccionado.getCodigo() + ": un encargo Retirado no puede editarse ni eliminarse.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminar() {
        Encargo seleccionado = tblEncargos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblMensaje.setText("Selecciona un encargo de la tabla para eliminar.");
            return;
        }
        if (seleccionado.estaEnUltimoEstado()) {
            lblMensaje.setText(seleccionado.getCodigo() + ": un encargo Retirado no puede editarse ni eliminarse.");
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Confirmar eliminación");
        alerta.setHeaderText(null);
        alerta.setContentText("¿Seguro que quieres eliminar el encargo " + seleccionado.getCodigo() + "?");

        Optional<ButtonType> respuesta = alerta.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                encargoDAO.eliminar(seleccionado.getCodigo());
                encargos.remove(seleccionado);
                tblEncargos.refresh();
                lblMensaje.setText(seleccionado.getCodigo() + " eliminado.");
            } catch (PersistenciaException e) {
                lblMensaje.setText(e.getMessage());
            }
        } else {
            lblMensaje.setText("Eliminación cancelada.");
        }
    }

    private void abrirFormulario(Encargo aEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("formulario-view.fxml"));
            Parent raiz = loader.load();

            FormularioController formulario = loader.getController();
            formulario.setDatos(encargos, clientes, aEditar);

            Scene escena = new Scene(raiz);
            escena.getStylesheets().add(Main.class.getResource("css/styles.css").toExternalForm());

            Stage ventana = new Stage();
            ventana.setTitle(aEditar == null ? "Nuevo encargo" : "Editar encargo");
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setScene(escena);
            ventana.showAndWait();

            if (formulario.getMensaje() != null) {
                lblMensaje.setText(formulario.getMensaje());
            }
            aplicarFiltro();
            tblEncargos.refresh();
        } catch (IOException e) {
            lblMensaje.setText("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void aplicarFiltro() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipo = cmbFiltroTipo.getValue() == null ? TODOS : cmbFiltroTipo.getValue();

        filtrados.setPredicate(e -> {
            boolean cumpleTipo = tipo.equals(TODOS) || e.getTipo().equals(tipo);
            boolean cumpleTexto = texto.isEmpty()
                    || e.getCodigo().toLowerCase().contains(texto)
                    || e.getCliente().getRut().toLowerCase().contains(texto)
                    || e.getCliente().getNombre().toLowerCase().contains(texto);
            return cumpleTipo && cumpleTexto;
        });
    }

    private double calcularDesinfeccionFinal(Encargo e, int cantidad) {
        if (e instanceof Desinfectable desinfectable) {
            return e.aplicarDescuento(desinfectable.calcularDesinfeccion(), cantidad);
        }
        return 0;
    }

    private void actualizarIndicadores() {
        double total = 0;
        for (Encargo e : filtrados) {
            int cantidad = Encargo.contarPorCliente(encargos, e.getCliente().getRut());
            total += e.calcularPrecioFinal(cantidad) + calcularDesinfeccionFinal(e, cantidad);
        }
        lblCantidad.setText("Encargos mostrados: " + filtrados.size());
        lblTotal.setText("Total mostrado: " + String.format(LOCALE_CL, "$%,.0f", total));
    }
}
