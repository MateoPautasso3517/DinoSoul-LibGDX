package pantallas;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.math.Rectangle;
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
    private final Texture jugar;
    private final Texture jugarApretado;
    private final Texture salir;
    private final Texture salirApretado;

    private final Rectangle areaJugar = new Rectangle();
    private final Rectangle areaSalir = new Rectangle();
    private boolean mouseAntes;
    private float mouseX;
    private float mouseY;


    public PantallaPausa(DinoSoulMain main, Screen pantallaAnterior) {
        this.main = main;
        this.batch = main.getBatch();
        this.pantallaAnterior = pantallaAnterior;

        viewport = new ScreenViewport();
        glyphLayout = new GlyphLayout();

        jugar = new Texture("assets/botonJugar.png");
        jugarApretado = new Texture("assets/botonJugarApretado.png");
        salir = new Texture("assets/botonSalir.png");
        salirApretado = new Texture("assets/botonSalirApretado.png");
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
        if (soltoSobre(areaJugar)) {
            main.setScreen(pantallaAnterior);
            return true;
        }
        if (soltoSobre(areaSalir)) {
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

        areaJugar.set(x, yJugar, ANCHO_BOTON, ALTO_BOTON);
        areaSalir.set(x, ySalir, ANCHO_BOTON, ALTO_BOTON);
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
        dibujarBoton(areaJugar, jugar, jugarApretado);
        dibujarBoton(areaSalir, salir, salirApretado);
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

    private void dibujarBoton(Rectangle area, Texture normal, Texture apretado) {
        Texture textura = normal;
        if (estaApretado(area)) {
            textura = apretado;
        }
        batch.draw(textura, area.x, area.y, area.width, area.height);
    }

    private boolean estaApretado(Rectangle area) {
        if (!Gdx.input.isButtonPressed(Input.Buttons.LEFT)) {
            return false;
        }
        return area.contains(mouseX, mouseY);
    }

    private boolean soltoSobre(Rectangle area) {
        boolean mouseAhora = Gdx.input.isButtonPressed(Input.Buttons.LEFT);
        boolean solto = mouseAntes && !mouseAhora;
        if (solto == false) {
            return false;
        }
        return area.contains(mouseX, mouseY);
    }
    @Override
    public void dispose() {
        jugar.dispose();
        jugarApretado.dispose();
        salir.dispose();
        salirApretado.dispose();
    }





}
