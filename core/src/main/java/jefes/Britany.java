package jefes;
import personajes.Personaje;

public class Britany extends Jefe {

    public Britany(float x, float y) {

        super(
            x,
            y,
            "assets/spritesheet_britany.png",
            700,
            25,
            150f / 16f,
            1f,
            8,
            3,
            24,
            3,
            36,
            37
        );

    }

    @Override
    protected void aplicarEfecto(Personaje personaje) {
    }

}
