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

    private int danio;
    private float velocidad;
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

    private float bonusVelocidad;
    private float tiempoBonusVelocidad;

    private float bonusDanio;
    private float tiempoBonusDanio;

    private float multiplicadorAtaque = 1f;
    private float tiempoBonusAtaque;

    private boolean tieneObjetivo;
    private float objetivoX;
    private float objetivoY;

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

        float destinoX = tieneObjetivo ? objetivoX : jugador.getX();
        float destinoY = tieneObjetivo ? objetivoY : jugador.getY();

        Vector2 direccion = new Vector2(
            destinoX - posicion.x,
            destinoY - posicion.y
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


        posicion.x += direccion.x * velocidad * delta;


        float viejaY = posicion.y;

        posicion.y += direccion.y * velocidad * delta;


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

        esperaAtaque = 1f / (ataquesPorSegundo * multiplicadorAtaque);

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

    public void irHacia(float x, float y) {

        objetivoX = x;
        objetivoY = y;
        tieneObjetivo = true;
    }

    public void olvidarObjetivo() {
        tieneObjetivo = false;
    }

    public void comerAlfajor() {
        agregarDanio(danio * 0.50f, 20f);
        agregarVelocidad(velocidad * 0.40f, 20f);
        agregarVelocidadAtaque(0.40f, 20f);
    }

    public void agregarVelocidad(float cantidad, float duracion) {

        velocidad -= bonusVelocidad;
        bonusVelocidad = cantidad;
        velocidad += bonusVelocidad;
        tiempoBonusVelocidad = duracion;

    }

    public void agregarDanio(float cantidad, float duracion) {

        danio -= bonusDanio;
        bonusDanio = cantidad;
        danio += bonusDanio;
        tiempoBonusDanio = duracion;

    }

    public void agregarVelocidadAtaque(float porcentaje, float duracion) {

        multiplicadorAtaque = 1f + porcentaje;
        tiempoBonusAtaque = duracion;

    }

    private void actualizarBonus(float delta) {

        if (tiempoBonusVelocidad > 0f) {

            tiempoBonusVelocidad -= delta;

            if (tiempoBonusVelocidad <= 0f) {

                velocidad -= bonusVelocidad;
                bonusVelocidad = 0f;
                tiempoBonusVelocidad = 0f;

            }
        }

        if (tiempoBonusDanio > 0f) {

            tiempoBonusDanio -= delta;

            if (tiempoBonusDanio <= 0f) {

                danio -= bonusDanio;
                bonusDanio = 0f;
                tiempoBonusDanio = 0f;

            }
        }

        if (tiempoBonusAtaque > 0f) {

            tiempoBonusAtaque -= delta;
            if (tiempoBonusAtaque <= 0f) {
                multiplicadorAtaque = 1f;
                tiempoBonusAtaque = 0f;

            }
        }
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
