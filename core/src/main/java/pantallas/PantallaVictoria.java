package pantallas;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.dinosoul.DinoSoulMain;

public class PantallaVictoria extends ScreenAdapter {
    private final DinoSoulMain main;
    private final Batch batch;
    private final Screen pantallaAnterior;

    private final Viewport viewport = new ScreenViewport();
    private final Texture fondo;

    private Sound sonidoVictoria = null;

    public PantallaVictoria(DinoSoulMain main, Screen pantallaAnterior) {

        this.main = main;
        this.batch = main.getBatch();
        this.pantallaAnterior = pantallaAnterior;
        this.fondo = new Texture("assets/pantallaVictoria.jpeg");

        if (sonidoVictoria == null) {
            sonidoVictoria = Gdx.audio.newSound(
                Gdx.files.internal("sonidos/sonido_victoria.wav")
            );
        }

    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void render(float delta) {

        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            liberar();
            main.setScreen(new PantallaJuego(main));
            return;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            liberar();
            Gdx.app.exit();
            return;
        }

        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        batch.draw(fondo, 0, 0, viewport.getWorldWidth(), viewport.getWorldHeight());
        batch.end();

    }

    @Override
    public void show() {
     sonidoVictoria.play();
    }

    private void liberar() {
        pantallaAnterior.dispose();
        dispose();
    }

    @Override
    public void dispose() {
        fondo.dispose();
        sonidoVictoria.dispose();
    }

}
