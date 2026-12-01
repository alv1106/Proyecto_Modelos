package cine.src.main.java.edu.modelos.cine.dominio;

public class PasarelaInterna implements PasarelaPago {

    @Override
    public boolean cobrar(String referencia, double monto) {
        return true;
    }
}