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

    private final Viewport viewport = new ScreenViewport();

    private Texture fondo;

    public PantallaInicio(DinoSoulMain main) {
        this.main = main;
        this.batch = main.getBatch();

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

        viewport.apply();
        batch.setProjectionMatrix(
            viewport.getCamera().combined
        );

        float ancho = viewport.getWorldWidth();
        float alto = viewport.getWorldHeight();

        batch.begin();

        batch.draw(fondo, 0, 0, ancho, alto);

        batch.end();
    }

}
