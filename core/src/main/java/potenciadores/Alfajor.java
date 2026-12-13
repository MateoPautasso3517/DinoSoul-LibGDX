package potenciadores;

import com.badlogic.gdx.graphics.Color;
import personajes.Personaje;

public class Alfajor extends Consumible {

    public Alfajor(float x, float y) {
        super("assets/alfajor.png", x, y, 2f, 3f);
    }


    @Override
    public void aplicarEfecto(Personaje personaje) {
        personaje.agregarVidaMax(personaje.getVidaMax() * 0.40f, 10f);
        personaje.agregarVida(50);
        personaje.agregarDanio(personaje.getDanio() * 0.50f, 10f);
        personaje.agregarVelocidad(personaje.getVelocidad() * 0.60f, 10f);
        personaje.agregarVelocidadAtaque(0.40f, 10f);

        personaje.setTinte(Color.CORAL);
    }
}
