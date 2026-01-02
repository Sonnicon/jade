package sonnicon.jade;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.physics.box2d.Box2D;
import sonnicon.jade.content.Content;
import sonnicon.jade.game.Clock;
import sonnicon.jade.game.Gamestate;
import sonnicon.jade.game.actions.Actions;
import sonnicon.jade.graphics.Renderer;
import sonnicon.jade.graphics.Textures;
import sonnicon.jade.gui.Gui;
import sonnicon.jade.input.Input;

public class Jade extends ApplicationAdapter {
    public static Renderer renderer;

    @Override
    public void create() {
        ShaderProgram.pedantic = false;


        Textures.init();
        renderer = new Renderer();
        Input.init();
        Gui.init();
        Content.init();
        Actions.init();
//        Collisions.init();
        Box2D.init();

        Gamestate.setState(Gamestate.State.menu);
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();
        Clock.frame(delta);
        Jade.renderer.render(delta);
    }

    @Override
    public void resize(int width, int height) {
        Jade.renderer.resize(width, height);
    }

    @Override
    public void dispose() {

    }
}
