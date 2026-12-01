package cine.src.main.java.edu.modelos.cine.dominio;
// ADAPTER: traduce pesos y boolean al formato de la pasarela externa.

public class PasarelaPagoAdapter implements PasarelaPago {

    private final PasarelaExterna externa;

    public PasarelaPagoAdapter(PasarelaExterna externa) {
        this.externa = externa;
    }

    @Override
    public boolean cobrar(String referencia, double monto) {
        String respuesta = externa.procesarPago(referencia, (long) (monto * 100), "COP");
        return respuesta.equals("APROBADO");
    }
}