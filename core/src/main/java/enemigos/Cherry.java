package enemigos;

import personajes.Personaje;

public class Cherry extends Enemigo {

    public Cherry(float x, float y) {
        super(x, y, "assets/Cherry.png", 45, 15, 90f / 16f, 1f);
    }

    @Override
    public void aplicarEfecto(Personaje jugador) {

    }
}
