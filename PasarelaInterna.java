
public class PasarelaInterna implements PasarelaPago {

    @Override
    public boolean cobrar(String referencia, double monto) {
        return true;
    }
}