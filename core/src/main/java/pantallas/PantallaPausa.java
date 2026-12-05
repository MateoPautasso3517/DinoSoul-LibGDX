package pantallas;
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
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.dinosoul.DinoSoulMain;

public class PantallaPausa extends ScreenAdapter {
    private static final float ANCHO_CAJA = 300f;
    private static final float ALTO_CAJA = 450f;
    private static final float GROSOR_BORDE = 3f;
    private static final Color COLOR_CAJA = new Color(0.91f, 0.84f, 0.60f, 1f);
    private static final Color COLOR_TEXTO = new Color(0.25f, 0.18f, 0.10f, 1f);

    private final DinoSoulMain main;
    private final Batch batch;
    private final Screen pantallaAnterior;
    private final Viewport viewport;
    private final Texture pixel;
    private final GlyphLayout glyphLayout;


    public PantallaPausa(DinoSoulMain main, Screen pantallaAnterior) {
        this.main = main;
        this.batch = main.getBatch();
        this.pantallaAnterior = pantallaAnterior;
        viewport = new ScreenViewport();
        pixel = crearPixel();
        glyphLayout = new GlyphLayout();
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
        if (quiereSalirDePausa()) {
            return;
        }
        pantallaAnterior.render(0f);
        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        float xCaja = (viewport.getWorldWidth() - ANCHO_CAJA) / 2f;
        float yCaja = (viewport.getWorldHeight() - ALTO_CAJA) / 2f;
        dibujarCaja(xCaja, yCaja);
        dibujarTextos(xCaja, yCaja);
        main.getFuenteHUD().getData().setScale(1f);
        batch.setColor(Color.WHITE);
        batch.end();
    }

    private boolean quiereSalirDePausa() {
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

    private void dibujarCaja(float x, float y) {
        batch.setColor(COLOR_CAJA);
        batch.draw(pixel, x, y, ANCHO_CAJA, ALTO_CAJA);
        batch.setColor(Color.TEAL);
        batch.draw(pixel, x, y, ANCHO_CAJA, GROSOR_BORDE);
        batch.draw(pixel, x, y + ALTO_CAJA - GROSOR_BORDE, ANCHO_CAJA, GROSOR_BORDE);
        batch.draw(pixel, x, y, GROSOR_BORDE, ALTO_CAJA);
        batch.draw(pixel, x + ANCHO_CAJA - GROSOR_BORDE, y, GROSOR_BORDE, ALTO_CAJA);
    }

    private void dibujarTextos(float xCaja, float yCaja) {
        float centroX = xCaja + ANCHO_CAJA / 2f;
        float y = yCaja + ALTO_CAJA - 60f;
        dibujarTexto("JUEGO PAUSADO", 1f, centroX, y);
        y -= 90f;
        dibujarTexto("REANUDAR", 0.9f, centroX, y);
        dibujarTexto("[ ESPACIO ]", 0.65f, centroX, y - 30f);
        y -= 110f;
        dibujarTexto("SALIR", 0.9f, centroX, y);
        dibujarTexto("[ ESC ]", 0.65f, centroX, y - 30f);
    }

    private void dibujarTexto(String texto, float escala, float centroX, float y) {
        BitmapFont fuente = main.getFuenteHUD();
        fuente.getData().setScale(escala);
        fuente.setColor(COLOR_TEXTO);
        glyphLayout.setText(fuente, texto);
        float x = centroX - glyphLayout.width / 2f;
        fuente.draw(batch, texto, x, y);
    }

    @Override
    public void dispose() {
        pixel.dispose();
    }
}
