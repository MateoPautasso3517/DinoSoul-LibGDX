package pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.dinosoul.DinoSoulMain;

public class PantallaInicio extends ScreenAdapter {

    private final DinoSoulMain main;
    private final Batch batch;
    private final BitmapFont font;

    private final Viewport viewport = new ScreenViewport();
    private final GlyphLayout layout = new GlyphLayout();

    private Texture fondo;

    public PantallaInicio(DinoSoulMain main) {
        this.main = main;
        this.batch = main.getBatch();
        this.font = main.getFuente();

        fondo = new Texture(
            Gdx.files.internal("assets/pantallaInicio.jpeg")
        );
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void render(float delta) {
        manejarEntrada();
        dibujarPantalla();
    }

    private void manejarEntrada() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            main.setScreen(new PantallaJuego(main));
        }
    }

    private void dibujarPantalla() {
        ScreenUtils.clear(Color.BLACK);

        viewport.apply();
        batch.setProjectionMatrix(
            viewport.getCamera().combined
        );

        float ancho = viewport.getWorldWidth();
        float alto = viewport.getWorldHeight();

        batch.begin();

        // Dibujar imagen de fondo
        batch.draw(fondo, 0, 0, ancho, alto);

        batch.end();
    }

    private void dibujarTextoCentrado(String texto, float centroX, float y) {
        layout.setText(font, texto);

        float x = centroX - layout.width / 2;

        font.draw(batch, layout, x, y);
    }

}
