package pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.dinosoul.DinoSoulMain;
import enums.Momento;

public class PantallaHistoria extends ScreenAdapter {

    private final String[] HISTORIA = {

        "Hola! Me llamo Oliver.",

        "Vivo en la gran ciudad, pero desde hace días nada es igual. Una parte de mi alma ha sido robada y el responsable es Britany, ¡mi contraparte dinosaurio!",

        "Ahora debo viajar a la misteriosa isla donde se esconde, enfrentarme a sus secuaces y derrotarlo para recuperar lo que me quitó.",

        "Mi alma está en juego. Mi destino, en tus manos.",

        "¿Me ayudarías a recuperarla?"
    };

    private final float TIEMPO_FADE = 1.5f;
    private final float TIEMPO_QUIETO = 2.5f;

    private final DinoSoulMain main;
    private final Batch batch;
    private final Viewport viewport = new ScreenViewport();
    private final GlyphLayout layout = new GlyphLayout();
    private final Color colorTexto = new Color(1f, 1f, 1f, 1f);

    private int indice;
    private float tiempo;
    private Momento momento = Momento.APARECIENDO;

    private Music musicaFondo;

    public PantallaHistoria(DinoSoulMain main) {

        this.main = main;
        this.batch = main.getBatch();

    }


    @Override
    public void resize(int width, int height) {

        viewport.update(width, height, true);

    }

    @Override
    public void render(float delta) {

        if (actualizar(delta)) {
            return;
        }

        dibujar();
    }

    private boolean actualizar(float delta) {

        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            return avanzar();

        }


        tiempo += delta;

        if (momento == Momento.APARECIENDO && tiempo >= TIEMPO_FADE) {

            momento = Momento.QUIETO;
            tiempo = 0f;

        } else if (momento == Momento.QUIETO && tiempo >= TIEMPO_QUIETO) {

            momento = Momento.FUNDIENDO;
            tiempo = 0f;

        } else if (momento == Momento.FUNDIENDO && tiempo >= TIEMPO_FADE) {

            return avanzar();

        }

        return false;

    }

    private boolean avanzar() {

        indice++;
        tiempo = 0f;
        momento = Momento.APARECIENDO;

        if (indice >= HISTORIA.length) {

            main.getFuente().setColor(Color.WHITE);
            main.setScreen(new PantallaInicio(main));
            return true;

        }

        return false;

    }
    private void dibujar() {

        ScreenUtils.clear(Color.BLACK);
        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);

        BitmapFont fuente = main.getFuente();
        colorTexto.a = calcularAlfa();
        fuente.setColor(colorTexto);

        float anchoTexto = viewport.getWorldWidth() * 0.7f;


        layout.setText(

            fuente,
            HISTORIA[indice],
            colorTexto,
            anchoTexto,
            Align.center,
            true

        );

        float x = (viewport.getWorldWidth() - anchoTexto) / 2f;
        float y = viewport.getWorldHeight() / 2f + layout.height / 2f;

        batch.begin();
        fuente.draw(batch, layout, x, y);
        batch.end();

        fuente.setColor(Color.WHITE);
    }

    private float calcularAlfa() {

        if (momento == Momento.APARECIENDO) {
            return tiempo / TIEMPO_FADE;
        }

        if (momento == Momento.FUNDIENDO) {
            return 1f - tiempo / TIEMPO_FADE;
        }

        return 1f;
    }

    @Override
    public void show() {
        if (musicaFondo == null) {
            musicaFondo = Gdx.audio.newMusic(
                Gdx.files.internal("sonidos/musica_introduccion.mp3")
            );

            musicaFondo.setVolume(0.2f);
            musicaFondo.setLooping(true);

            musicaFondo.play();
        }
    }

    @Override
    public void hide() {
        if (musicaFondo != null) {
            musicaFondo.stop();
        }
    }


}



