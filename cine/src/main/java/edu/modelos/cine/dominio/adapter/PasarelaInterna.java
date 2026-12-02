package edu.modelos.cine.dominio.adapter;

public class PasarelaInterna implements PasarelaPago {

    @Override
    public boolean cobrar(String referencia, double monto) {
        return true;
    }
}