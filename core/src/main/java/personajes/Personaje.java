package personajes;

import armas.Arma;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public abstract class Personaje {

    private  final float ANCHO = 2f;
    private  final float ALTO = 2f;
    private  final float DURACION_FRAME = 0.12f;
    private  final int CANTIDAD_FRAMES = 4;

    private final int ABAJO = 0;
    private final int IZQUIERDA = 1;
    private final int DERECHA = 2;
    private final int ARRIBA = 3;

    private final Vector2 posicion;
    private final Vector2 direccion = new Vector2();

    private final Texture textura;
    private final TextureRegion[][] frames;

    private Arma arma;

    private TextureRegion frame;
    private Color tinte = Color.WHITE;

    private float velocidad;
    private float tiempoAnim;

    private int fila = ABAJO;

    private int vida;
    private int vidaMax;

    private float danio;

    private float bonusVelocidad;
    private float tiempoBonus;

    private float bonusDanio;
    private float tiempoBonusDanio;

    private float bonusVidaMax;
    private float tiempoBonusVidaMax;

    private float ralentizacion;
    private float tiempoRalentizacion;

    private float multiplicadorAtaque = 1f;
    private float tiempoBonusAtaque;

    private Sound sonidoDanio;

    public Personaje(
        float x,
        float y,
        String rutaSheet,
        int frameAncho,
        int frameAlto,
        float velocidad,
        int vidaMax,
        int danio,
        Arma arma
    ) {
        this.posicion = new Vector2(x, y);
        this.velocidad = velocidad;

        this.textura = new Texture(rutaSheet);
        this.frames = TextureRegion.split(textura, frameAncho, frameAlto);

        this.frame = frames[ABAJO][0];

        this.vidaMax = vidaMax;
        this.vida = vidaMax;

        this.danio = danio;
        this.arma = arma;


        if (sonidoDanio == null) {
            sonidoDanio = Gdx.audio.newSound(
                Gdx.files.internal("sonidos/recibirDanioPersonaje.wav")
            );
        }


    }

    public void actualizar(
        float delta,
        float mouseX,
        float mouseY,
        TiledMapTileLayer colisiones
    ) {
        actualizarMovimiento(delta, colisiones);
        actualizarArma(delta, mouseX, mouseY);
        actualizarBonus(delta);
    }

    private void actualizarMovimiento(
        float delta,
        TiledMapTileLayer colisiones
    ) {
        leerMovimiento();

        int columna;

        if (direccion.len2() > 0f) {
            actualizarDireccion();
            actualizarAnimacion(delta);

            direccion.nor();

            moverHorizontal(delta, colisiones);
            moverVertical(delta, colisiones);

            columna = (int) (tiempoAnim / DURACION_FRAME) % CANTIDAD_FRAMES;

        } else {
            tiempoAnim = 0f;
            columna = 0;
        }

        frame = frames[fila][columna];
    }

    private void leerMovimiento() {
        direccion.set(0f, 0f);

        if (Gdx.input.isKeyPressed(Input.Keys.W)
            || Gdx.input.isKeyPressed(Input.Keys.UP)) {
            direccion.y += 1f;
        }

        if (Gdx.input.isKeyPressed(Input.Keys.S)
            || Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            direccion.y -= 1f;
        }

        if (Gdx.input.isKeyPressed(Input.Keys.A)
            || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            direccion.x -= 1f;
        }

        if (Gdx.input.isKeyPressed(Input.Keys.D)
            || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            direccion.x += 1f;
        }
    }

    private void actualizarDireccion() {
        if (Math.abs(direccion.x) > Math.abs(direccion.y)) {
            fila = direccion.x > 0f ? DERECHA : IZQUIERDA;
        } else {
            fila = direccion.y > 0f ? ARRIBA : ABAJO;
        }
    }

    private void actualizarAnimacion(float delta) {
        tiempoAnim += delta;
    }

    private void moverHorizontal(
        float delta,
        TiledMapTileLayer colisiones
    ) {
        float viejaX = posicion.x;

        posicion.x += direccion.x * velocidad * delta;

        if (hayColision(colisiones, posicion.x, posicion.y)) {
            posicion.x = viejaX;
        }
    }

    private void moverVertical(
        float delta,
        TiledMapTileLayer colisiones
    ) {
        float viejaY = posicion.y;

        posicion.y += direccion.y * velocidad * delta;

        if (hayColision(colisiones, posicion.x, posicion.y)) {
            posicion.y = viejaY;
        }
    }

    private void actualizarArma(
        float delta,
        float mouseX,
        float mouseY
    ) {
        if (arma != null) {
            arma.setMultiplicadorVelocidadAtaque(multiplicadorAtaque);
            arma.actualizar(
                delta,
                posicion.x,
                posicion.y,
                mouseX,
                mouseY
            );
        }
    }

    private void actualizarBonus(float delta) {
        actualizarBonusVelocidad(delta);
        actualizarBonusDanio(delta);
        actualizarRalentizacion(delta);
        actualizarBonusVidaMax(delta);
        actualizarBonusAtaque(delta);
    }


    private void actualizarBonusAtaque(float delta) {

        if (tiempoBonusAtaque <= 0f) {
            return;
        }

        tiempoBonusAtaque -= delta;

        if (tiempoBonusAtaque <= 0f) {

            multiplicadorAtaque = 1f;
            tiempoBonusAtaque = 0f;

        }
    }

    private void actualizarBonusVidaMax(float delta) {

        if (tiempoBonusVidaMax <= 0f) {
            return;
        }

        tiempoBonusVidaMax -= delta;

        if (tiempoBonusVidaMax <= 0f) {

            vidaMax -= Math.round(bonusVidaMax);
            bonusVidaMax = 0f;
            tiempoBonusVidaMax = 0f;

            if (vida > vidaMax) {
                vida = vidaMax;
            }

        }
    }

    private void actualizarBonusVelocidad(float delta) {
        if (tiempoBonus <= 0f) {
            return;
        }

        tiempoBonus -= delta;

        if (tiempoBonus <= 0f) {
            velocidad -= bonusVelocidad;
            bonusVelocidad = 0f;
            tiempoBonus = 0f;

            if (tinte == Color.YELLOW) {
                setTinte(Color.WHITE);
            } else if (tinte == Color.BROWN) {
                setTinte(Color.PURPLE);
            } else {
                setTinte(Color.WHITE);
            }
        }
    }

    private void actualizarBonusDanio(float delta) {
        if (tiempoBonusDanio <= 0f) {
            return;
        }

        tiempoBonusDanio -= delta;

        if (tiempoBonusDanio <= 0f) {
            danio -= bonusDanio;
            bonusDanio = 0f;
            tiempoBonusDanio = 0f;

            if (tinte == Color.PURPLE) {
                setTinte(Color.WHITE);
            } else if (tinte == Color.BROWN) {
                setTinte(Color.YELLOW);
            }
        }
    }

    private void actualizarRalentizacion(float delta) {
        if (tiempoRalentizacion <= 0f) {
            return;
        }

        tiempoRalentizacion -= delta;

        if (tiempoRalentizacion <= 0f) {
            velocidad += ralentizacion;
            ralentizacion = 0f;
            tiempoRalentizacion = 0f;
            setTinte(Color.WHITE);
        }
    }

    private boolean hayColision(TiledMapTileLayer capa, float x, float y) {
        int tileX = (int) x;
        int tileY = (int) y;

        if (tileX < 0 || tileY < 0
            || tileX >= capa.getWidth()
            || tileY >= capa.getHeight()) {
            return true;
        }

        return capa.getCell(tileX, tileY) != null;
    }

    public void dibujar(Batch batch) {
        batch.setColor(tinte);

        batch.draw(
            frame,
            posicion.x - ANCHO / 2f,
            posicion.y - ALTO / 2f,
            ANCHO,
            ALTO
        );

        batch.setColor(Color.WHITE);

        if (arma != null) {
            arma.dibujar(batch);
        }
    }

    public Rectangle obtenerLimites() {
        return new Rectangle(
            posicion.x - ANCHO / 2f,
            posicion.y - ALTO / 2f,
            ANCHO,
            ALTO
        );
    }

    public void agregarVida(int cantidad) {
        vida = Math.min(vida + cantidad, vidaMax);
    }

    public void agregarVelocidadAtaque(float porcentaje, float duracion) {
        multiplicadorAtaque = 1f + porcentaje;
        tiempoBonusAtaque = duracion;
    }

    public void agregarVidaMax(float cantidad, float duracion) {

        vidaMax -= Math.round(bonusVidaMax);
        bonusVidaMax = cantidad;

        vidaMax += Math.round(bonusVidaMax);
        if (vida > vidaMax) {
            vida = vidaMax;
        }

        tiempoBonusVidaMax = duracion;
    }

    public void agregarVelocidad(float cantidad, float duracion) {
        velocidad -= bonusVelocidad;

        bonusVelocidad = cantidad;
        velocidad += bonusVelocidad;

        tiempoBonus = duracion;
    }

    public void restarVelocidad(float porcentaje, float duracion) {
        velocidad += ralentizacion;

        ralentizacion = velocidad * porcentaje;
        velocidad -= ralentizacion;

        tiempoRalentizacion = duracion;
    }


    public void agregarDanio(float cantidad, float duracion) {
        danio -= bonusDanio;

        bonusDanio = cantidad;
        danio += bonusDanio;

        tiempoBonusDanio = duracion;
    }

    public void recibirDanio(int cantidad) {

        vida -= cantidad;
        if (vida < 0) {
            vida = 0;
        }

        sonidoDanio.play();
    }

    public void dispose() {
        textura.dispose();

        if (arma != null) {
            arma.dispose();
        }
    }

    public float getX() {
        return posicion.x;
    }

    public float getY() {
        return posicion.y;
    }

    public Arma getArma() {
        return arma;
    }

    public float getVelocidad() {
        return velocidad;
    }

    public float getDanio() {
        return danio;
    }

    public int getVida() {
        return vida;
    }

    public int getVidaMax() {
        return vidaMax;
    }

    public void setTinte(Color tinte) {
        this.tinte = tinte;
    }

    public Color getTinte() {
        return tinte;
    }
}
