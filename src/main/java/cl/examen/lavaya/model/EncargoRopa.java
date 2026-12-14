package cl.examen.lavaya.model;

public class EncargoRopa extends Encargo implements Desinfectable {

    public static final String TIPO = "Ropa";
    public static final int CAPACIDAD = 10;
    private static final double PRECIO_KG = 2500;
    private static final double PRECIO_PLANCHADO = 3000;
    private static final double DESINFECCION = 1000;

    private boolean planchado;
    private int peso;

    public EncargoRopa(String codigo, String descripcion, Cliente cliente,
                       boolean planchado, int peso) {
        super(codigo, descripcion, cliente);
        this.planchado = planchado;
        setPeso(peso);
    }

    public boolean isPlanchado() {
        return planchado;
    }

    public int getPeso() {
        return peso;
    }

    public void setPlanchado(boolean planchado) {
        this.planchado = planchado;
    }

    public void setPeso(int peso) {
        if (peso < 1 || peso > 20) {
            throw new IllegalArgumentException("Peso: debe ser un número entero entre 1 y 20 kg.");
        }
        this.peso = peso;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecio() {
        return peso * PRECIO_KG + (planchado ? PRECIO_PLANCHADO : 0);
    }

    @Override
    public double calcularDesinfeccion() {
        return DESINFECCION;
    }
}