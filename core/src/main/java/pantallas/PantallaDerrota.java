package pantallas;

import botones.Boton;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.dinosoul.DinoSoulMain;

public class PantallaDerrota extends ScreenAdapter {

    private static final float ANCHO_BOTON = 340f;
    private static final float ALTO_BOTON = 110f;
    private static final float ESPACIO_BOTONES = 24f;

    private final DinoSoulMain main;
    private final Batch batch;
    private final Screen pantallaAnterior;
    private final Viewport viewport;
    private final GlyphLayout glyphLayout;
    private final Texture pixel;

    private final Boton botonJugar;
    private final Boton botonSalir;

    private boolean mouseAntes;
    private float mouseX;
    private float mouseY;

    public PantallaDerrota(DinoSoulMain main, Screen pantallaAnterior) {
        this.main = main;
        this.batch = main.getBatch();
        this.pantallaAnterior = pantallaAnterior;

        viewport = new ScreenViewport();
        glyphLayout = new GlyphLayout();
        pixel = crearPixel();

        botonJugar = new Boton("assets/botonJugar.png", "assets/botonJugarApretado.png");
        botonSalir = new Boton("assets/botonSalir.png", "assets/botonSalirApretado.png");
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
        viewport.update(width, height, true);
        pantallaAnterior.resize(width, height);
    }

    @Override
    public void render(float delta) {
        pantallaAnterior.render(0f);
        viewport.apply();
        actualizarAreas();
        actualizarMouse();

        if (salioConMouse()) {
            return;
        }

        dibujarMenu();
        mouseAntes = Gdx.input.isButtonPressed(Input.Buttons.LEFT);
    }

    private boolean salioConMouse() {
        if (botonJugar.soltoSobre(mouseAntes, mouseX, mouseY)) {
            liberar();
            main.setScreen(new PantallaJuego(main));
            return true;
        }

        if (botonSalir.soltoSobre(mouseAntes, mouseX, mouseY)) {
            liberar();
            Gdx.app.exit();
            return true;
        }

        return false;
    }

    private void liberar() {
        pantallaAnterior.dispose();
        dispose();
    }

    private void actualizarAreas() {
        float altoGrupo = ALTO_BOTON * 2f + ESPACIO_BOTONES;
        float x = viewport.getWorldWidth() / 2f - ANCHO_BOTON / 2f;
        float ySalir = viewport.getWorldHeight() / 2f - altoGrupo / 2f;
        float yJugar = ySalir + ALTO_BOTON + ESPACIO_BOTONES;

        botonJugar.ubicar(x, yJugar, ANCHO_BOTON, ALTO_BOTON);
        botonSalir.ubicar(x, ySalir, ANCHO_BOTON, ALTO_BOTON);
    }

    private void actualizarMouse() {
        Vector3 mouse = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
        viewport.unproject(mouse);
        mouseX = mouse.x;
        mouseY = mouse.y;
    }

    private void dibujarMenu() {
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();

        dibujarTinteRojo();
        dibujarTitulo();

        boolean presionado = Gdx.input.isButtonPressed(Input.Buttons.LEFT);
        botonJugar.dibujar(batch, mouseX, mouseY, presionado);
        botonSalir.dibujar(batch, mouseX, mouseY, presionado);

        batch.setColor(Color.WHITE);
        batch.end();
    }

    private void dibujarTinteRojo() {
        batch.setColor(1f, 0f, 0f, 0.45f);
        batch.draw(pixel, 0, 0, viewport.getWorldWidth(), viewport.getWorldHeight());
        batch.setColor(Color.WHITE);
    }

    private void dibujarTitulo() {
        BitmapFont fuente = main.getFuente();
        fuente.getData().setScale(1f);
        fuente.setColor(Color.WHITE);

        String texto = "HAS PERDIDO";
        glyphLayout.setText(fuente, texto);

        float x = viewport.getWorldWidth() / 2f - glyphLayout.width / 2f;
        float y = viewport.getWorldHeight() - 40f;
        fuente.draw(batch, texto, x, y);
    }

    @Override
    public void dispose() {
        botonJugar.dispose();
        botonSalir.dispose();
        pixel.dispose();
    }
}
