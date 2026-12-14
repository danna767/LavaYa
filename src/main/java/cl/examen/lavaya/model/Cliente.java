package cl.examen.lavaya.model;

public class Cliente {

    private String rut;
    private String nombre;
    private String telefono;

    public Cliente(String rut, String nombre, String telefono) {
        setRut(rut);
        setNombre(nombre);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public String getNombre() {
        return nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setRut(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("RUT: no puede estar vacío.");
        }
        rut = rut.trim().toUpperCase();

        int guion = rut.indexOf('-');
        if (guion == -1 || guion != rut.length() - 2) {
            throw new IllegalArgumentException("RUT: debe tener el formato 12345678-9.");
        }

        String numero = rut.substring(0, guion);
        if (numero.length() < 7 || numero.length() > 8) {
            throw new IllegalArgumentException("RUT: debe tener 7 u 8 números antes del guion.");
        }
        for (int i = 0; i < numero.length(); i++) {
            if (!Character.isDigit(numero.charAt(i))) {
                throw new IllegalArgumentException("RUT: antes del guion solo puede haber números.");
            }
        }

        char dv = rut.charAt(rut.length() - 1);
        if (!Character.isDigit(dv) && dv != 'K') {
            throw new IllegalArgumentException("RUT: el dígito verificador debe ser un número o K.");
        }

        this.rut = rut;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("Nombre del cliente: no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.trim().length() != 9) {
            throw new IllegalArgumentException("Teléfono: debe tener exactamente 9 dígitos.");
        }
        telefono = telefono.trim();
        for (int i = 0; i < telefono.length(); i++) {
            if (!Character.isDigit(telefono.charAt(i))) {
                throw new IllegalArgumentException("Teléfono: solo puede tener números.");
            }
        }
        this.telefono = telefono;
    }

    @Override
    public String toString() {
        return rut + " - " + nombre;
    }
}