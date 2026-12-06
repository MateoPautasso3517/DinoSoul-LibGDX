package enemigos;

import personajes.Personaje;

public class Kiwi extends Enemigo {

    public Kiwi(float x, float y) {
        super(x, y, "assets/Kiwi.png", 80, 10, 90f / 16f, 0.8f);
    }

    @Override
    public void aplicarEfecto(Personaje jugador) {

    }
}
