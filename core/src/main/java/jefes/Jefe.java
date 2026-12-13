package jefes;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import personajes.Personaje;

public abstract class Jefe {
    private final float TAMANIO = 3f;
    private final int FRAME = 108;
    private final float DURACION_FRAME = 0.1f;

    private final Vector2 posicion;
    private final Texture textura;
    private final TextureRegion[] frames;
    private TextureRegion frame;

    private final int danio;
    private final float velocidad;
    private final float ataquesPorSegundo;
    private int vida;
    private final int frameCaminata;
    private final int cantidadCaminata;
    private final int frameAtaque;
    private final int cantidadAtaque;
    private final int frameDanio1;
    private final int frameDanio2;

    private float esperaAtaque;
    private float tiempoAnim;
    private boolean miraIzquierda;
    private boolean atacando;

    private boolean recibiendoDanio;

    private final Sound sonidoDanio;
    private final Sound rugido;

    public Jefe(
        float x,
        float y,
        String rutaImagen,
        int vidaMax,
        int danio,
        float velocidad,
        float ataquesPorSegundo,
        int frameCaminata,
        int cantidadCaminata,
        int frameAtaque,
        int cantidadAtaque,
        int frameDanio1,
        int frameDanio2
    ) {

        this.posicion = new Vector2(x, y);
        this.textura = new Texture(rutaImagen);

        TextureRegion[][] grilla = TextureRegion.split(textura, FRAME, FRAME);
        this.frames = new TextureRegion[grilla.length * grilla[0].length];

        int indice = 0;

        for (int fila = 0; fila < grilla.length; fila++) {

            for (int columna = 0; columna < grilla[0].length; columna++) {
                frames[indice] = grilla[fila][columna];
                indice++;

            }
        }

        this.frameCaminata = frameCaminata;
        this.cantidadCaminata = cantidadCaminata;
        this.frameAtaque = frameAtaque;
        this.cantidadAtaque = cantidadAtaque;
        this.frameDanio1 = frameDanio1;
        this.frameDanio2 = frameDanio2;
        this.frame = frames[frameCaminata];
        this.vida = vidaMax;
        this.danio = danio;
        this.velocidad = velocidad;

        this.ataquesPorSegundo = ataquesPorSegundo;

        sonidoDanio = Gdx.audio.newSound(
            Gdx.files.internal("sonidos/britany_recibir_danio.mp3")
        );

        rugido = Gdx.audio.newSound(
            Gdx.files.internal("sonidos/rugido.wav")
        );

    }

    public void actualizar(float delta, Personaje jugador, TiledMapTileLayer colisiones) {

        if (vida <= 0) {
            return;
        }

        moverHacia(jugador, delta, colisiones);
        intentarAtacar(delta, jugador);
        actualizarFrame(delta);
    }

    private void moverHacia(Personaje jugador, float delta, TiledMapTileLayer colisiones) {

        Vector2 direccion = new Vector2(
            jugador.getX() - posicion.x,
            jugador.getY() - posicion.y
        );

        if (direccion.len2() == 0f) {
            return;
        }

        if (obtenerLimites().overlaps(jugador.obtenerLimites())) {
            return;
        }

        direccion.nor();

        if (direccion.x < 0f) {
            miraIzquierda = true;
        }

        if (direccion.x > 0f) {
            miraIzquierda = false;
        }

        float viejaX = posicion.x;

        posicion.x += direccion.x * velocidad * delta;

        if (hayPared(colisiones, posicion.x, posicion.y)) {

            posicion.x = viejaX;
        }

        float viejaY = posicion.y;

        posicion.y += direccion.y * velocidad * delta;

        if (hayPared(colisiones, posicion.x, posicion.y)) {

            posicion.y = viejaY;
        }

    }
    private boolean hayPared(TiledMapTileLayer capa, float x, float y) {

        int tileX = (int) x;
        int tileY = (int) y;

        if (tileX < 0 || tileY < 0
            || tileX >= capa.getWidth()
            || tileY >= capa.getHeight()) {
            return true;
        }

        return capa.getCell(tileX, tileY) != null;
    }

    private void intentarAtacar(float delta, Personaje jugador) {

        esperaAtaque -= delta;

        if (esperaAtaque > 0f) {
            return;
        }

        if (!obtenerLimites().overlaps(jugador.obtenerLimites())) {
            return;
        }

        jugador.recibirDanio(danio);

        aplicarEfecto(jugador);

        esperaAtaque = 1f / ataquesPorSegundo;

        if (!recibiendoDanio) {
            atacando = true;
            tiempoAnim = 0f;
        }

    }
    private void actualizarFrame(float delta) {

        tiempoAnim += delta;

        int paso = (int) (tiempoAnim / DURACION_FRAME);

        if (recibiendoDanio) {
            if (paso >= 2) {
                recibiendoDanio = false;
                tiempoAnim = 0f;
                frame = frames[frameCaminata];
                return;
            }

            frame = frames[paso == 0 ? frameDanio1 : frameDanio2];
            return;
        }

        if (atacando) {

            if (paso >= cantidadAtaque) {
                atacando = false;
                tiempoAnim = 0f;
                frame = frames[frameCaminata];
                return;
            }

            frame = frames[frameAtaque + paso];
            return;
        }

        int columna = paso % cantidadCaminata;
        frame = frames[frameCaminata + columna];

    }

    protected abstract void aplicarEfecto(Personaje jugador);

    public void recibirDanio(int cantidad) {

        vida -= cantidad;

        if (vida < 0) {
            vida = 0;
        }

        recibiendoDanio = true;
        atacando = false;
        tiempoAnim = 0f;

    }

    public void rugir() {
        rugido.play();
    }

    public void sonarDanio() {

        sonidoDanio.play();
    }

    public boolean estaVivo() {

        return vida > 0;

    }

    public float getX() {
        return posicion.x;
    }

    public float getY() {
        return posicion.y;
    }

    public void dibujar(Batch batch) {

        if (vida <= 0) {
            return;
        }

        float escalaX = miraIzquierda ? -1f : 1f;
        batch.draw(
            frame,
            posicion.x - TAMANIO / 2f,
            posicion.y - TAMANIO / 2f,
            TAMANIO / 2f,
            TAMANIO / 2f,
            TAMANIO,
            TAMANIO,
            escalaX,
            1f,
            0f
        );

    }

    public Rectangle obtenerLimites() {
        return new Rectangle(
            posicion.x - TAMANIO / 2f,
            posicion.y - TAMANIO / 2f,
            TAMANIO,
            TAMANIO
        );
    }

    public void dispose() {
        textura.dispose();
        sonidoDanio.dispose();
        rugido.dispose();
    }
}
