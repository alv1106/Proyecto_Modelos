package cine.src.main.java.edu.modelos.cine.dominio;
// Sistema de un tercero (simulado). No se modifica. Habla en centavos y con texto.
public class PasarelaExterna {

    public String procesarPago(String referencia, long centavos, String moneda) {
        // Simulacion: rechaza pagos de mas de $50.000
        if (centavos > 5000000) {
            return "RECHAZADO";
        }
        return "APROBADO";
    }
}