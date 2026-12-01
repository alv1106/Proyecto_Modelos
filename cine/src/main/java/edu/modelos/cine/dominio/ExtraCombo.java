package cine.src.main.java.edu.modelos.cine.dominio;
public abstract class ExtraCombo implements Combo {
    protected final Combo combo;

    protected ExtraCombo(Combo combo) {
        if (combo == null) {
            throw new IllegalArgumentException("El combo a decorar no puede ser nulo");
        }
        this.combo = combo;
    }
}

