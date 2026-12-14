package cl.examen.lavaya.model;

import java.util.List;

public class EncargoCalzado extends Encargo implements Desinfectable {

    public static final String TIPO = "Calzado";
    public static final int CAPACIDAD = 8;
    public static final List<String> MATERIALES = List.of("Tela", "Cuero", "Gamuza");
    private static final double PRECIO_PAR = 6000;
    private static final double RECARGO_PAR = 2000;

    private String material;
    private int pares;

    public EncargoCalzado(String codigo, String descripcion, Cliente cliente,
                          String material, int pares) {
        super(codigo, descripcion, cliente);
        setMaterial(material);
        setPares(pares);
    }

    public String getMaterial() {
        return material;
    }

    public int getPares() {
        return pares;
    }

    public void setMaterial(String material) {
        if (!MATERIALES.contains(material)) {
            throw new IllegalArgumentException("Material: debe ser Tela, Cuero o Gamuza.");
        }
        this.material = material;
    }

    public void setPares(int pares) {
        if (pares < 1 || pares > 5) {
            throw new IllegalArgumentException("Pares: debe ser un número entero entre 1 y 5.");
        }
        this.pares = pares;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecio() {
        double precio = pares * PRECIO_PAR;
        if (!material.equals("Tela")) {
            precio += pares * RECARGO_PAR;
        }
        return precio;
    }

    @Override
    public double calcularDesinfeccion() {
        return calcularPrecio() * 0.10;
    }
}