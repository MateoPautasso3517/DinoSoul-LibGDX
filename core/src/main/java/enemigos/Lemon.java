package enemigos;

import personajes.Personaje;

public class Lemon extends Enemigo {

    public Lemon(float x, float y) {
        super(x, y, "assets/Lemon.png", 35, 10, 120f / 16f, 1f);
    }

    @Override
    public void aplicarEfecto(Personaje jugador) {

    }
}
