package pantallas;

import botones.Boton;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.dinosoul.DinoSoulMain;

public class PantallaPausa extends ScreenAdapter {

    private static final float ANCHO_BOTON = 340f;
    private static final float ALTO_BOTON = 110f;
    private static final float ESPACIO_BOTONES = 24f;

    private final DinoSoulMain main;
    private final Batch batch;
    private final Screen pantallaAnterior;
    private final Viewport viewport;
    private final GlyphLayout glyphLayout;

    private final Boton botonJugar;
    private final Boton botonSalir;

    private boolean mouseAntes;
    private float mouseX;
    private float mouseY;

    public PantallaPausa(DinoSoulMain main, Screen pantallaAnterior) {
        this.main = main;
        this.batch = main.getBatch();
        this.pantallaAnterior = pantallaAnterior;

        viewport = new ScreenViewport();
        glyphLayout = new GlyphLayout();

        botonJugar = new Boton("assets/botonJugar.png", "assets/botonJugarApretado.png");
        botonSalir = new Boton("assets/botonSalir.png", "assets/botonSalirApretado.png");
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        pantallaAnterior.resize(width, height);
    }

    @Override
    public void render(float delta) {
        if (salioConTeclado()) {
            return;
        }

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

    private boolean salioConTeclado() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            main.setScreen(pantallaAnterior);
            return true;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            Gdx.app.exit();
            return true;
        }

        return false;
    }

    private boolean salioConMouse() {
        if (botonJugar.soltoSobre(mouseAntes, mouseX, mouseY)) {
            main.setScreen(pantallaAnterior);
            return true;
        }

        if (botonSalir.soltoSobre(mouseAntes, mouseX, mouseY)) {
            Gdx.app.exit();
            return true;
        }

        return false;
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
        batch.setColor(Color.WHITE);

        dibujarTitulo();

        boolean presionado = Gdx.input.isButtonPressed(Input.Buttons.LEFT);
        botonJugar.dibujar(batch, mouseX, mouseY, presionado);
        botonSalir.dibujar(batch, mouseX, mouseY, presionado);

        BitmapFont fuente = main.getFuenteHUD();
        fuente.getData().setScale(1f);
        fuente.setColor(Color.WHITE);
        batch.end();
    }

    private void dibujarTitulo() {
        BitmapFont fuente = main.getFuentePausa();
        fuente.getData().setScale(1f);
        fuente.setColor(Color.GREEN);

        String texto = "JUEGO PAUSADO";
        glyphLayout.setText(fuente, texto);

        float x = viewport.getWorldWidth() / 2f - glyphLayout.width / 2f;
        float y = viewport.getWorldHeight() - 40f;
        fuente.draw(batch, texto, x, y);
    }

    @Override
    public void dispose() {
        botonJugar.dispose();
        botonSalir.dispose();
    }
}
