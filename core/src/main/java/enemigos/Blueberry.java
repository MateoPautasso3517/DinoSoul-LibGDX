package enemigos;

import com.badlogic.gdx.graphics.Color;
import personajes.Personaje;

public class Blueberry extends Enemigo {

    public Blueberry(float x, float y) {
        super(x, y, "assets/Blueberry.png", 30, 8, 85f / 16f, 0.9f);
    }

    @Override
    protected void aplicarEfecto(Personaje jugador) {
        jugador.restarVelocidad(0.20f, 2f);
        jugador.setTinte(Color.BLUE);
    }

}
