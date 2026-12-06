package botones;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Rectangle;

public class Boton {

    private final Texture normal;
    private final Texture apretado;
    private final Rectangle area = new Rectangle();

    public Boton(String rutaNormal, String rutaApretado) {
        normal = new Texture(rutaNormal);
        apretado = new Texture(rutaApretado);
    }

    public void ubicar(float x, float y, float ancho, float alto) {
        area.set(x, y, ancho, alto);
    }

    public void dibujar(Batch batch, float mouseX, float mouseY, boolean presionado) {
        Texture textura = normal;
        if (presionado && area.contains(mouseX, mouseY)) {
            textura = apretado;
        }

        batch.draw(textura, area.x, area.y, area.width, area.height);
    }

    public boolean soltoSobre(boolean mouseAntes, float mouseX, float mouseY) {
        boolean mouseAhora = Gdx.input.isButtonPressed(Input.Buttons.LEFT);
        boolean solto = mouseAntes && mouseAhora == false;

        if (solto == false) {
            return false;
        }

        return area.contains(mouseX, mouseY);
    }

    public void dispose() {
        normal.dispose();
        apretado.dispose();
    }
}
