package enemigos;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import utilidades.Aleatorio;

public class GeneradorEnemigos {
    private static final int INTENTOS = 12;
    private static final float MARGEN = 2f;

    private final float anchoMapa;
    private final float altoMapa;

    private final TiledMapTileLayer colisiones;
    private float tiempoHastaProximo = 3f;

    public GeneradorEnemigos(float anchoMapa, float altoMapa, TiledMapTileLayer colisiones) {
        this.anchoMapa = anchoMapa;
        this.altoMapa = altoMapa;
        this.colisiones = colisiones;
    }

    public Enemigo actualizar(float delta, OrthographicCamera camara, float tiempoJuego) {
        tiempoHastaProximo -= delta;
        if (tiempoHastaProximo > 0f) {
            return null;
        }
        tiempoHastaProximo = esperaSegunTiempo(tiempoJuego);
        return crearAfuera(camara);
    }
    private int esperaSegunTiempo(float tiempoJuego) {
        if (tiempoJuego >= 240f) {
            return Aleatorio.generarEntero(1, 2);
        }
        if (tiempoJuego >= 120f) {
            return Aleatorio.generarEntero(2, 3);
        }
        return Aleatorio.generarEntero(3, 5);
    }

    private Enemigo crearAfuera(OrthographicCamera camara) {
        float mitadAncho = camara.viewportWidth * camara.zoom / 2f;
        float mitadAlto = camara.viewportHeight * camara.zoom / 2f;

        float izquierda = camara.position.x - mitadAncho;
        float derecha = camara.position.x + mitadAncho;
        float abajo = camara.position.y - mitadAlto;
        float arriba = camara.position.y + mitadAlto;

        for (int i = 0; i < INTENTOS; i++) {

            int lado = Aleatorio.generarEntero(0, 3);

            float x = 0f;
            float y = 0f;

            boolean valido = false;

            if (lado == 0 && izquierda > MARGEN + 1f) {
                x = (float) Aleatorio.generarDouble(0, izquierda - MARGEN);
                y = (float) Aleatorio.generarDouble(0, altoMapa - 1);
                valido = true;
            }

            if (lado == 1 && derecha + MARGEN < anchoMapa - 1f) {
                x = (float) Aleatorio.generarDouble(derecha + MARGEN, anchoMapa - 1);
                y = (float) Aleatorio.generarDouble(0, altoMapa - 1);
                valido = true;
            }

            if (lado == 2 && abajo > MARGEN + 1f) {
                x = (float) Aleatorio.generarDouble(0, anchoMapa - 1);
                y = (float) Aleatorio.generarDouble(0, abajo - MARGEN);
                valido = true;
            }

            if (lado == 3 && arriba + MARGEN < altoMapa - 1f) {
                x = (float) Aleatorio.generarDouble(0, anchoMapa - 1);
                y = (float) Aleatorio.generarDouble(arriba + MARGEN, altoMapa - 1);
                valido = true;
            }

            if (valido && hayPared(x, y) == false) {
                return elegir(x, y);
            }

        }
        return null;
    }

    private boolean hayPared(float x, float y) {

        int tileX = (int) x;
        int tileY = (int) y;

        if (tileX < 0 || tileY < 0
            || tileX >= colisiones.getWidth()
            || tileY >= colisiones.getHeight()) {
            return true;
        }

        return colisiones.getCell(tileX, tileY) != null;
    }

    private Enemigo elegir(float x, float y) {

        int sorteo = Aleatorio.generarEntero(0, 3);

        if (sorteo == 0) {
            return new Blueberry(x, y);
        }

        if (sorteo == 1) {
            return new Lemon(x, y);
        }

        if (sorteo == 2) {
            return new Cherry(x, y);
        }

        return new Kiwi(x, y);
    }
}
