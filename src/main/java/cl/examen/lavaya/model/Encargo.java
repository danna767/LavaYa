package cl.examen.lavaya.model;

import java.util.List;

public abstract class Encargo {

    public static final String RECIBIDO = "Recibido";
    public static final String LISTO = "Listo";
    public static final String RETIRADO = "Retirado";
    public static final List<String> ESTADOS = List.of(RECIBIDO, LISTO, RETIRADO);

    private String codigo;
    private String descripcion;
    private String estado;
    private Cliente cliente;

    protected Encargo(String codigo, String descripcion, Cliente cliente) {
        setCodigo(codigo);
        setDescripcion(descripcion);
        setCliente(cliente);
        this.estado = RECIBIDO;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getEstado() {
        return estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    private void setCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("Código: no puede estar vacío.");
        }
        codigo = codigo.trim().toUpperCase();
        if (codigo.length() != 8 || !codigo.startsWith("ENC-")) {
            throw new IllegalArgumentException("Código: debe tener el formato ENC-0001.");
        }
        for (int i = 4; i < 8; i++) {
            if (!Character.isDigit(codigo.charAt(i))) {
                throw new IllegalArgumentException("Código: después de ENC- deben ir 4 números.");
            }
        }
        this.codigo = codigo;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new IllegalArgumentException("Descripción: no puede estar vacía.");
        }
        this.descripcion = descripcion.trim();
    }

    public void setEstado(String estado) {
        if (!ESTADOS.contains(estado)) {
            throw new IllegalArgumentException("Estado: debe ser Recibido, Listo o Retirado.");
        }
        this.estado = estado;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente: debe seleccionar o registrar un cliente.");
        }
        this.cliente = cliente;
    }

    public abstract String getTipo();

    public abstract double calcularPrecio();
}