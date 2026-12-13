package pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.dinosoul.DinoSoulMain;
import enemigos.Blueberry;
import enemigos.Enemigo;
import enemigos.GeneradorEnemigos;
import jefes.Britany;
import jefes.Jefe;
import personajes.Oliver;
import personajes.Personaje;
import potenciadores.*;
import sun.security.krb5.internal.crypto.Des;
import utilidades.Aleatorio;

import java.util.ArrayList;
import java.util.List;

public class PantallaJuego extends ScreenAdapter {

    private  final float ANCHO = 16f;
    private  final float ALTO = 9f;
    private  final float ZOOM_CAMARA = 2.3f;
    private  final float UNIDAD_MUNDO = 1 / 16f;

    private final DinoSoulMain main;
    private final Batch batch;

    private TiledMap mapa;
    private OrthogonalTiledMapRenderer mapRenderer;

    private final Viewport viewportJuego;
    private final Viewport viewportHUD = new ScreenViewport();

    private float anchoMapa;
    private float altoMapa;
    private float tiempoJuego;

    private Personaje personaje;
    private TiledMapTileLayer colisiones;

    private final List<Consumible> consumibles = new ArrayList<>();
    private GeneradorPotenciadores generador;

    private final List<Enemigo> enemigos = new ArrayList<>();
    private GeneradorEnemigos generadorEnemigos;

    private final Texture corazon;
    private final Texture reloj;
    private final Texture pixel;

    private Music musicaFondo;
    private Sound sonidoAlarma;

    private final float TAM_ICONO_SONIDO = 40f;
    private final float MARGEN_SONIDO = 16f;

    private final Texture sonidoOn;
    private final Texture sonidoOff;
    private final Rectangle botonSonido = new Rectangle();
    private boolean sonidoActivo = true;

    private final GlyphLayout avisoLayout = new GlyphLayout();
    private float tiempoAviso;
    private boolean aviso2Minutos;
    private boolean aviso4Minutos;

    private Jefe jefe;
    private boolean jefeAparecio;
    private int faseCamara;
    private float tiempoCamara;
    private final Vector2 camaraDesde = new Vector2();
    private final Vector2 camaraHasta = new Vector2();

    private final Texture flecha;

    private Alfajor alfajorJefe;

    public PantallaJuego(DinoSoulMain main) {
        this.main = main;
        this.batch = main.getBatch();

        viewportJuego = new ExtendViewport(ANCHO, ALTO);

        inicializarMapa();
        inicializarPersonaje();

        corazon = new Texture("assets/Corazon.png");
        reloj = new Texture("assets/reloj.png");
        sonidoOn = new Texture("assets/VolumenOn.png");
        sonidoOff = new Texture("assets/VolumenOff.png");
        pixel = crearPixel();

        if (sonidoAlarma == null) {
            sonidoAlarma = Gdx.audio.newSound(
                Gdx.files.internal("sonidos/Alarma.wav")
            );
        }

        flecha = new Texture("assets/flecha.png");

    }

    private void inicializarMapa() {
        mapa = new TmxMapLoader().load(
            "MapaDinosoul/mapaMARarena.tmx"
        );

        mapRenderer = new OrthogonalTiledMapRenderer(
            mapa,
            UNIDAD_MUNDO
        );

        MapProperties props = mapa.getProperties();

        int anchoTiles = props.get("width", Integer.class);
        int altoTiles = props.get("height", Integer.class);

        int tileAncho = props.get("tilewidth", Integer.class);
        int tileAlto = props.get("tileheight", Integer.class);

        anchoMapa = anchoTiles * tileAncho * UNIDAD_MUNDO;
        altoMapa = altoTiles * tileAlto * UNIDAD_MUNDO;

        colisiones = (TiledMapTileLayer) mapa.getLayers().get("Colisiones");
        generador = new GeneradorPotenciadores(anchoMapa, altoMapa, colisiones);
        generadorEnemigos = new GeneradorEnemigos(anchoMapa, altoMapa, colisiones);
    }

    private void inicializarPersonaje() {
        float centroX = anchoMapa / 2f;
        float centroY = altoMapa / 2f;

        personaje = new Oliver(centroX, centroY);
    }

    private Texture crearPixel() {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);

        pixmap.setColor(Color.WHITE);
        pixmap.fill();

        Texture textura = new Texture(pixmap);

        pixmap.dispose();

        return textura;
    }

    @Override
    public void resize(int width, int height) {
        viewportJuego.update(width, height, false);
        viewportHUD.update(width, height, true);
        actualizarAreaBotonSonido();
    }

    @Override
    public void render(float delta) {

        if (delta == 0f) {
            dibujarJuego();
            dibujarHUD();
            return;
        }

        if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.SPACE)) {
            if (musicaFondo != null) musicaFondo.pause();
            main.setScreen(new PantallaPausa(main, this));
            return;
        }

        actualizarJuego(delta);

        if (personaje.getVida() <= 0) {
            main.setScreen(new PantallaDerrota(main, this));
            return;
        }

        if (jefeAparecio && jefe != null && !jefe.estaVivo()) {
            main.setScreen(new PantallaVictoria(main, this));
            return;
        }

        dibujarJuego();
        dibujarHUD();
    }


    private void actualizarJuego(float delta) {
        actualizarCamara();

        Vector3 mouse = new Vector3(
            Gdx.input.getX(),
            Gdx.input.getY(),
            0
        );

        viewportJuego.getCamera().unproject(mouse);

        personaje.actualizar(
            delta,
            mouse.x,
            mouse.y,
            colisiones
        );

        golpearEnemigos();

        for (Consumible consumible : consumibles) {
            consumible.actualizarYVerificar(personaje);
        }

        verificarSonido();

        tiempoJuego += delta;

        actualizarAviso(delta);

        OrthographicCamera camara = (OrthographicCamera) viewportJuego.getCamera();

        if (Gdx.input.isKeyJustPressed(Input.Keys.T)) {
            tiempoJuego = 300f;
            aviso2Minutos = true;
            aviso4Minutos = true;
        }


        intentarAparecerJefe(camara);
        if (jefeAparecio == false) {
            Enemigo nuevoEnemigo = generadorEnemigos.actualizar(delta, camara, tiempoJuego);
            if (nuevoEnemigo != null) {
                enemigos.add(nuevoEnemigo);
            }
        }
        if (faseCamara != 0) {
            actualizarPlano(delta, camara);
            return;
        }

        if (jefe != null && jefe.estaVivo()) {

            if (alfajorJefe != null && alfajorJefe.fueRecolectado() == false) {
                jefe.irHacia(alfajorJefe.getCentroX(), alfajorJefe.getCentroY());
            } else if (jefe != null) {
                jefe.olvidarObjetivo();
            }


            jefe.actualizar(delta, personaje, colisiones);

            if (alfajorJefe != null
                && alfajorJefe.fueRecolectado() == false
                && alfajorJefe.toca(jefe.obtenerLimites())) {
                jefe.comerAlfajor();
                alfajorJefe.consumir();
            }


        }

        Consumible nuevo = generador.actualizar(delta);

        if (nuevo != null) {
            consumibles.add(nuevo);
        }

        for (Enemigo enemigo : enemigos) {
          enemigo.actualizar(delta, personaje, colisiones);
        }

    }


    private void intentarAparecerJefe(OrthographicCamera camara) {

        if (jefeAparecio || tiempoJuego < 300f) {
            return;
        }

        Vector2 punto = puntoAfuera(camara);

        if (punto == null) {
            return;
        }

        for (Enemigo enemigo : enemigos) {
            enemigo.dispose();
        }

        enemigos.clear();

        jefe = new Britany(punto.x, punto.y);

        jefe.rugir();
        jefeAparecio = true;
        faseCamara = 1;
        tiempoCamara = 0f;

        camaraDesde.set(camara.position.x, camara.position.y);
        camaraHasta.set(jefe.getX(), jefe.getY());

        Vector2 puntoAlfajor = buscarAlfajor();
        alfajorJefe = new Alfajor(puntoAlfajor.x, puntoAlfajor.y);
        consumibles.add(alfajorJefe);
    }

    private void actualizarPlano(float delta, OrthographicCamera camara) {
        tiempoCamara += delta;

        float t = MathUtils.clamp(tiempoCamara / 1.5f, 0f, 1f);
        float x = MathUtils.lerp(camaraDesde.x, camaraHasta.x, t);
        float y = MathUtils.lerp(camaraDesde.y, camaraHasta.y, t);

        camara.position.set(x, y, 0);
        camara.update();

        viewportJuego.apply();

        if (tiempoCamara < 1.5f) {
            return;
        }

        tiempoCamara = 0f;

        if (faseCamara == 1) {

            faseCamara = 2;
            camaraDesde.set(jefe.getX(), jefe.getY());
            camaraHasta.set(jefe.getX(), jefe.getY());

        } else if (faseCamara == 2) {

            faseCamara = 3;
            camaraDesde.set(jefe.getX(), jefe.getY());
            camaraHasta.set(personaje.getX(), personaje.getY());

        } else {
            faseCamara = 0;
        }

    }

    private Vector2 puntoAfuera(OrthographicCamera camara) {

        float margen = 2f;
        float mitadAncho = camara.viewportWidth * camara.zoom / 2f;
        float mitadAlto = camara.viewportHeight * camara.zoom / 2f;
        float izquierda = camara.position.x - mitadAncho;
        float derecha = camara.position.x + mitadAncho;
        float abajo = camara.position.y - mitadAlto;
        float arriba = camara.position.y + mitadAlto;

        for (int i = 0; i < 12; i++) {

            int lado = Aleatorio.generarEntero(0, 3);
            float x = 0f;
            float y = 0f;

            boolean valido = false;

            if (lado == 0 && izquierda > margen + 1f) {

                x = (float) Aleatorio.generarDouble(0, izquierda - margen);
                y = (float) Aleatorio.generarDouble(0, altoMapa - 1);
                valido = true;

            }
            if (lado == 1 && derecha + margen < anchoMapa - 1f) {

                x = (float) Aleatorio.generarDouble(derecha + margen, anchoMapa - 1);
                y = (float) Aleatorio.generarDouble(0, altoMapa - 1);
                valido = true;

            }
            if (lado == 2 && abajo > margen + 1f) {

                x = (float) Aleatorio.generarDouble(0, anchoMapa - 1);
                y = (float) Aleatorio.generarDouble(0, abajo - margen);
                valido = true;

            }
            if (lado == 3 && arriba + margen < altoMapa - 1f) {

                x = (float) Aleatorio.generarDouble(0, anchoMapa - 1);
                y = (float) Aleatorio.generarDouble(arriba + margen, altoMapa - 1);
                valido = true;

            }

            if (valido && !hayPared(x, y)) {
                return new Vector2(x, y);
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



    private void golpearEnemigos() {

        if (personaje.getArma() != null && personaje.getArma().puedeGolpear()) {

            boolean yaSono = false;

            for (Enemigo enemigo : enemigos) {

                if (enemigo.estaVivo() && personaje.getArma().obtenerLimites().overlaps(enemigo.obtenerLimites())) {

                    enemigo.recibirDanio((int) personaje.getDanio());

                    if (!yaSono) {
                        enemigo.sonarDanio();
                        yaSono = true;
                    }
                }
            }

            if (jefe != null && jefe.estaVivo() && personaje.getArma().obtenerLimites().overlaps(jefe.obtenerLimites())) {

                jefe.recibirDanio((int) personaje.getDanio());
                jefe.sonarDanio();

            }

        }
    }

    private void actualizarCamara() {

        if (faseCamara != 0) {
            return;
        }
        OrthographicCamera camara =
            (OrthographicCamera) viewportJuego.getCamera();

        camara.zoom = ZOOM_CAMARA;

        float mitadAncho = camara.viewportWidth * camara.zoom / 2f;
        float mitadAlto = camara.viewportHeight * camara.zoom / 2f;

        float x = personaje.getX();
        float y = personaje.getY();

        if (anchoMapa > mitadAncho * 2) {
            x = MathUtils.clamp(x, mitadAncho, anchoMapa - mitadAncho);
        } else {
            x = anchoMapa / 2f;
        }

        if (altoMapa > mitadAlto * 2) {
            y = MathUtils.clamp(y, mitadAlto, altoMapa - mitadAlto);
        } else {
            y = altoMapa / 2f;
        }

        camara.position.set(x, y, 0);
        camara.update();

        viewportJuego.apply();
    }

    private void dibujarJuego() {
        OrthographicCamera camara =
            (OrthographicCamera) viewportJuego.getCamera();

        mapRenderer.setView(camara);
        mapRenderer.render();

        batch.setProjectionMatrix(camara.combined);
        batch.begin();

        personaje.dibujar(batch);

        for (Consumible consumible : consumibles) {
            consumible.dibujar(batch);
        }

        for (Enemigo enemigo : enemigos) {
            enemigo.dibujar(batch);
        }

        if (jefe != null) {
            jefe.dibujar(batch);
        }

        dibujarFlechaAlfajor();

        batch.end();
    }

    private void dibujarHUD() {
        viewportHUD.apply();

        batch.setProjectionMatrix(
            viewportHUD.getCamera().combined
        );

        batch.begin();

        dibujarBarraVida();
        dibujarTemporizador();
        dibujarIconoSonido();

        dibujarAviso();

        batch.end();
    }

    private void dibujarTemporizador() {
        BitmapFont fuente = main.getFuenteTemporizador();

        int total = (int) tiempoJuego;
        int minutos = total / 60;
        int segundos = total % 60;

        String texto = minutos + ":" +
            (segundos < 10 ? "0" : "") + segundos;

        float tamIcono = 32f;
        float espacio = 8f;
        float anchoTexto = 70f;

        float anchoGrupo = tamIcono + espacio + anchoTexto;

        float x = viewportHUD.getWorldWidth() / 2f - anchoGrupo / 2f;
        float y = 16f;

        batch.draw(reloj, x, y, tamIcono, tamIcono);

        fuente.draw(
            batch,
            texto,
            x + tamIcono + espacio,
            y + 24f
        );
    }

    private void dibujarBarraVida() {
        float anchoBarra = 200f;
        float altoBarra = 20f;

        float anchoGrupo = 32f + 8f + anchoBarra;

        float x = viewportHUD.getWorldWidth() / 2f - anchoGrupo / 2f;
        float y = viewportHUD.getWorldHeight() - 50f;

        float barraX = x + 40f;
        float barraY = y + 6f;

        float porcentaje = MathUtils.clamp(
            personaje.getVida() / (float) personaje.getVidaMax(),
            0f,
            1f
        );

        batch.draw(corazon, x, y, 32f, 32f);


        batch.setColor(Color.DARK_GRAY);
        batch.draw(pixel, barraX, barraY, anchoBarra, altoBarra);


        batch.setColor(Color.RED);

        batch.draw(
            pixel,
            barraX,
            barraY,
            anchoBarra * porcentaje,
            altoBarra
        );

        batch.setColor(Color.WHITE);

        BitmapFont fuenteHUD = main.getFuenteHUD();

        fuenteHUD.draw(
            batch,
            personaje.getVida() + "/" + personaje.getVidaMax(),
            barraX + 8f,
            barraY + 19f
        );
    }

    private void actualizarAreaBotonSonido() {
        float x = viewportHUD.getWorldWidth() - TAM_ICONO_SONIDO - MARGEN_SONIDO;
        float y = viewportHUD.getWorldHeight() - TAM_ICONO_SONIDO - MARGEN_SONIDO;
        botonSonido.set(x, y, TAM_ICONO_SONIDO, TAM_ICONO_SONIDO);
    }

    private void dibujarIconoSonido() {
        Texture textura = sonidoActivo ? sonidoOn : sonidoOff;
        batch.draw(
            textura,
            botonSonido.x,
            botonSonido.y,
            botonSonido.width,
            botonSonido.height
        );
    }

    private void verificarSonido() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.Q)) {
            sonidoActivo = !sonidoActivo;
        }

        aplicarEstadoMusica();
    }

    private void aplicarEstadoMusica() {
        if (musicaFondo == null) {
            return;
        }

        if (sonidoActivo) {
            musicaFondo.setVolume(1f);
            if (!musicaFondo.isPlaying()) {
                musicaFondo.play();
            }
        } else {
            musicaFondo.setVolume(0f);
            musicaFondo.stop();
        }
    }

    private void actualizarAviso(float delta) {
        if (!aviso2Minutos && tiempoJuego >= 120f) {
            aviso2Minutos = true;
            tiempoAviso = 2f;
            sonidoAlarma.play();
        }
        if (!aviso4Minutos && tiempoJuego >= 240f) {
            aviso4Minutos = true;
            tiempoAviso = 2f;
            sonidoAlarma.play();
        }

        if (tiempoAviso > 0f) {
            tiempoAviso -= delta;
        }

    }

    private void dibujarAviso() {
        if (tiempoAviso <= 0f) {
            return;
        }

        BitmapFont fuente = main.getFuente();
        fuente.getData().setScale(1f);
        fuente.setColor(Color.RED);

        String texto = "los dinosaurios se estan enfadando...";
        avisoLayout.setText(fuente, texto);

        float x = viewportHUD.getWorldWidth() / 2f - avisoLayout.width / 2f;
        float y = viewportHUD.getWorldHeight() - 80f;
        fuente.draw(batch, texto, x, y);

        fuente.setColor(Color.WHITE);
    }

    private Vector2 buscarAlfajor() {

        for (int i = 0; i < 40; i++) {
            float x = (float) Aleatorio.generarDouble(1, anchoMapa - 2);
            float y = (float) Aleatorio.generarDouble(1, altoMapa - 2);
            if (hayPared(x, y)) {
                continue;
            }
            float alOliver = Vector2.dst2(x, y, personaje.getX(), personaje.getY());
            float aBritany = Vector2.dst2(x, y, jefe.getX(), jefe.getY());
            if (alOliver < aBritany) {
                return new Vector2(x, y);
            }
        }
        return new Vector2(
            MathUtils.lerp(jefe.getX(), personaje.getX(), 0.85f),
            MathUtils.lerp(jefe.getY(), personaje.getY(), 0.85f)
        );
    }

    private void dibujarFlechaAlfajor() {

        if (alfajorJefe == null || alfajorJefe.fueRecolectado()) {
            return;
        }

        float dx = alfajorJefe.getCentroX() - personaje.getX();
        float dy = alfajorJefe.getCentroY() - personaje.getY();


        OrthographicCamera camara =
            (OrthographicCamera) viewportJuego.getCamera();

        float mitadAncho = camara.viewportWidth * camara.zoom / 2f;
        float mitadAlto = camara.viewportHeight * camara.zoom / 2f;

        boolean enPantalla =
            Math.abs(alfajorJefe.getCentroX() - camara.position.x) < mitadAncho
                && Math.abs(alfajorJefe.getCentroY() - camara.position.y) < mitadAlto;

        if (enPantalla) {
            return;
        }

        Vector2 direccion = new Vector2(dx, dy);

        direccion.nor();

        float distancia = 1.8f;

        float alto = 1.4f;
        float ancho = alto * flecha.getWidth() / flecha.getHeight();

        float angulo = MathUtils.atan2(dy, dx) * MathUtils.radiansToDegrees;

        float x = personaje.getX() + direccion.x * distancia;
        float y = personaje.getY() + direccion.y * distancia;

        batch.draw(
            flecha,
            x - ancho / 2f,
            y - alto / 2f,
            ancho / 2f,
            alto / 2f,
            ancho,
            alto,
            1f,
            1f,
            angulo + 90f,
            0,
            0,
            flecha.getWidth(),
            flecha.getHeight(),
            false,
            false
        );
    }

    @Override
    public void show() {
        if (musicaFondo == null) {
            musicaFondo = Gdx.audio.newMusic(
                Gdx.files.internal("sonidos/musica_fondo.wav")
            );

            musicaFondo.setVolume(0.2f);
            musicaFondo.setLooping(true);
        }
        aplicarEstadoMusica();
    }

    @Override
    public void hide() {
        if (musicaFondo != null) {
            musicaFondo.stop();
        }
    }

    @Override
    public void dispose() {
        if (musicaFondo != null) {
            musicaFondo.dispose();
        }

        mapRenderer.dispose();
        mapa.dispose();
        personaje.dispose();

        corazon.dispose();
        reloj.dispose();
        pixel.dispose();

        for (Consumible consumible : consumibles) {
            consumible.dispose();
        }

        for (Enemigo enemigo : enemigos) {
            enemigo.dispose();
        }

        sonidoOn.dispose();
        sonidoOff.dispose();

        if (jefe != null) {
            jefe.dispose();
        }

        flecha.dispose();
    }
}
