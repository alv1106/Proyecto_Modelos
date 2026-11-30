import java.util.HashMap;
import java.util.Map;


public abstract class Sala {

    // Cada fila tiene 10 sillas: la capacidad debe ser multiplo de 10 (40 = filas A..D).
    private static final int sillasPorFila = 10;
    private final String id;
    private final int capacidad;
    private final Map<String, Silla> sillas = new HashMap<>();   // "A1" -> Silla

    public Sala(String id, int capacidad) {
        this.id = id;
        if (capacidad <= 0 || capacidad % sillasPorFila  != 0) {
            throw new IllegalArgumentException("Capacidad invalida (multiplo de 10): " + capacidad);
        }
        this.capacidad = capacidad;
        for (int f = 0; f < getFilas(); f++) {
            for (int n = 1; n <= sillasPorFila ; n++) {
                Silla silla = new Silla((char) ('A' + f), n);
                sillas.put(silla.codigo(), silla);
            }
        }
    }

    public abstract String categoria();
    public abstract int recargo();


    public int getFilas() { return capacidad / sillasPorFila ; }

    public Silla buscarSilla(String codigo) {
        Silla silla = codigo == null ? null : sillas.get(codigo.toUpperCase());
        if (silla == null) {
            throw new IllegalArgumentException("La silla no existe en la sala: " + codigo);
        }
        return silla;
    }
}