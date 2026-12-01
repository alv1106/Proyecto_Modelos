package cine.src.main.java.edu.modelos.cine.dominio;
public abstract class ConstruirSala {

    public Sala crearSala(String id, int capacidad) {
        if (capacidad > capacidadMaxima()) {
            throw new IllegalArgumentException(
                "Este tipo de sala admite maximo " + capacidadMaxima() + " sillas");
        }
        return construirSala(id, capacidad);
    }

    protected abstract int capacidadMaxima();
    protected abstract Sala construirSala(String id, int capacidad);  // FACTORY METHOD
}