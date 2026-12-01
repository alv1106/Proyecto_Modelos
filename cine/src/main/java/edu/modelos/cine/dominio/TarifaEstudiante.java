package cine.src.main.java.edu.modelos.cine.dominio;
public class TarifaEstudiante implements Tarifa {

    @Override
    public double aplicar(double subtotal) {
        return subtotal * 0.90;
    }

    @Override
    public String nombre() {
        return "estudiante";
    }
}