package enemigos;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import personajes.Personaje;

public abstract class Enemigo {
    private static final float TAMANIO = 1.5f;

    private  final int FRAME = 24;
    private  final float DURACION_FRAME = 0.1f;
    private  final int FRAME_CAMINATA = 4;
    private  final int CANTIDAD_CAMINATA = 7;
    private final int FRAME_ATAQUE = 11;
    private final int CANTIDAD_ATAQUE = 3;
    private final int FRAME_DANIO_1 = 14;
    private final int FRAME_DANIO_2 = 16;

    private final Vector2 posicion;
    private final Texture textura;

    private final TextureRegion[] frames;
    private TextureRegion frame;

    private final int danio;
    private final float velocidad;
    private final float ataquesPorSegundo;
    private int vida;

    private float esperaAtaque;
    private float tiempoAnim;
    private boolean miraIzquierda;
    private boolean atacando;
    private boolean recibiendoDanio;

    private Sound sonidoDanio;

    public Enemigo(
        float x,
        float y,
        String rutaImagen,
        int vidaMax,
        int danio,
        float velocidad,
        float ataquesPorSegundo
    ) {
        this.posicion = new Vector2(x, y);
        this.textura = new Texture(rutaImagen);

        if (sonidoDanio == null) {
            sonidoDanio = Gdx.audio.newSound(
                Gdx.files.internal("sonidos/enemigoDaño.wav")
            );
        }

        TextureRegion[][] grilla = TextureRegion.split(textura, FRAME, FRAME);
        this.frames = grilla[0];
        this.frame = frames[FRAME_CAMINATA];
        this.vida = vidaMax;
        this.danio = danio;
        this.velocidad = velocidad;
        this.ataquesPorSegundo = ataquesPorSegundo;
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
                frame = frames[FRAME_CAMINATA];
                return;
            }

            if (paso == 0) {
                frame = frames[FRAME_DANIO_1];
            } else {
                frame = frames[FRAME_DANIO_2];
            }

            return;
        }

        if (atacando) {
            if (paso >= CANTIDAD_ATAQUE) {

                atacando = false;
                tiempoAnim = 0f;
                frame = frames[FRAME_CAMINATA];
                return;

            }

            frame = frames[FRAME_ATAQUE + paso];
            return;
        }

        int columna = paso % CANTIDAD_CAMINATA;
        frame = frames[FRAME_CAMINATA + columna];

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

    public void sonarDanio() {
        sonidoDanio.play();
    }

    public boolean estaVivo() {
        return vida > 0;
    }

    public void dibujar(Batch batch) {

        if (vida <= 0) {
            return;
        }

        float escalaX = 1f;
        if (miraIzquierda) {
            escalaX = -1f;

        }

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
    }
}
