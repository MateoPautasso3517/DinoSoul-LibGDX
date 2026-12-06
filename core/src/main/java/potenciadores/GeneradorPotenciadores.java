package potenciadores;

import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import utilidades.Aleatorio;

public class GeneradorPotenciadores {

    private static final int PESO_TOTAL = 370;
    private static final int INTENTOS = 8;
    private final float anchoMapa;
    private final float altoMapa;
    private final TiledMapTileLayer colisiones;
    private float tiempoHastaProximo = 3f;

   public GeneradorPotenciadores(float anchoMapa, float altoMapa, TiledMapTileLayer colisiones) {
        this.anchoMapa = anchoMapa;
        this.altoMapa = altoMapa;
        this.colisiones = colisiones;
    }

    public Consumible actualizar(float delta) {
        tiempoHastaProximo -= delta;

        if (tiempoHastaProximo > 0f) {
            return null;
        }

        tiempoHastaProximo = (float) Aleatorio.generarDouble(4, 6);
        return crearAleatorio();
    }

    private Consumible crearAleatorio() {

        for (int i = 0; i < INTENTOS; i++) {
            float x = (float) Aleatorio.generarDouble(0, anchoMapa - 1);
            float y = (float) Aleatorio.generarDouble(0, altoMapa - 1);

            if (hayPared(x, y) == false) {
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

    private Consumible elegir(float x, float y) {
        int sorteo = Aleatorio.generarEntero(0, PESO_TOTAL - 1);

        if (sorteo < 100) {
            return new Cereza(x, y);
        }

        if (sorteo < 200) {
            return new Frutilla(x, y);
        }

        if (sorteo < 300) {
            return new Banana(x, y);
        }

        if (sorteo < 330) {
            return new Sandia(x, y);
        }

        if (sorteo < 350) {
            return new Limon(x, y);
        }

        return new Uva(x, y);
    }

}
