package sonnicon.jade.entity.components.player;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Vector2;
import sonnicon.jade.Jade;
import sonnicon.jade.content.Content;
import sonnicon.jade.entity.Entity;
import sonnicon.jade.entity.components.Component;
import sonnicon.jade.entity.components.storage.StorageComponent;
import sonnicon.jade.entity.components.world.DynamicCollisionComponent;
import sonnicon.jade.game.Clock;
import sonnicon.jade.game.Gamestate;
import sonnicon.jade.game.IPosition;
import sonnicon.jade.generated.EventTypes;
import sonnicon.jade.graphics.RenderLayer;
import sonnicon.jade.graphics.draw.CachedDrawBatch;
import sonnicon.jade.graphics.particles.CrossParticle;
import sonnicon.jade.gui.StageIngame;
import sonnicon.jade.util.Directions;
import sonnicon.jade.util.IComparable;
import sonnicon.jade.util.Utils;

import java.util.HashSet;

//todo remove all of this

public class KeyboardMovementComponent extends Component implements Clock.IOnFrame {
    protected StorageComponent storageComponent;

    private boolean pPressed = false;
    private boolean spacePressed = false;

    private Vector2 lastDir = new Vector2();

    private static final EventTypes.EntityMoveEvent onEntityMove = KeyboardMovementComponent::onMoveEvent;

    protected static void onMoveEvent(Entity entity, IPosition from, IPosition to) {
        ((CachedDrawBatch) RenderLayer.terrainTop.batch).invalidate();
        ((CachedDrawBatch) RenderLayer.terrainSides.batch).invalidate();
        ((CachedDrawBatch) RenderLayer.fow.batch).invalidate();
        Content.viewOverlay.moveTo(to);
        Jade.renderer.camera.position.x = to.getX();
        Jade.renderer.camera.position.y = to.getY();
        Jade.renderer.updateCamera();
        Jade.renderer.events.handle(EventTypes.CameraMoveEvent.class, Jade.renderer.camera);
    }

    @Override
    public void addToEntity(Entity entity) {
        super.addToEntity(entity);
        Clock.register(this);
        storageComponent = entity.getComponent(StorageComponent.class);

        entity.events.register(onEntityMove);
        onMoveEvent(entity, null, entity);
    }

    @Override
    public void removeFromEntity(Entity entity) {
        super.removeFromEntity(entity);
        Clock.unregister(this);

        entity.events.unregister(onEntityMove);
    }

    @Override
    public HashSet<Class<? extends Component>> getDependencies() {
        return Utils.setFrom(StorageComponent.class);
    }

    @Override
    public void onFrame(float delta) {
        //todo this function needs to go away

        if (Gdx.input.isKeyPressed(Input.Keys.I)) {
            ((StageIngame) Gamestate.State.ingame.getStage()).panelInventory.show(storageComponent.storage);
        }

        if (pPressed && !Gdx.input.isKeyPressed(Input.Keys.P)) {
            pPressed = false;
        } else if (!pPressed && Gdx.input.isKeyPressed(Input.Keys.P)) {
            pPressed = true;


        }

        if (Gdx.input.isKeyPressed(Input.Keys.SPACE)) {
            if (!spacePressed) {
                spacePressed = true;
                Clock.tick(0.1f);
            }
        } else {
            spacePressed = false;
        }
        Clock.tick(100f);

        DynamicCollisionComponent cc = entity.getComponent(DynamicCollisionComponent.class);
        if (cc != null) {
            //todo replace this allocation
            Vector2 moveDir = new Vector2();
            if (Gdx.input.isKeyPressed(Input.Keys.W)) Directions.add(moveDir, Directions.NORTH);
            if (Gdx.input.isKeyPressed(Input.Keys.A)) Directions.add(moveDir, Directions.WEST);
            if (Gdx.input.isKeyPressed(Input.Keys.S)) Directions.add(moveDir, Directions.SOUTH);
            if (Gdx.input.isKeyPressed(Input.Keys.D)) Directions.add(moveDir, Directions.EAST);
            moveDir.setLength(64000f);

            if (Math.abs(moveDir.x) + Math.abs(moveDir.y) > 0.1f) {


                cc.body.applyForceToCenter(moveDir.x, moveDir.y, true);

                // boost
                if (Vector2.dst2(moveDir.x, moveDir.y, lastDir.x, lastDir.y) > 0.1f) {
                    // Where are we boosting
                    lastDir.scl(-1f).add(moveDir).scl(0.12f);

                    Vector2 currentVelocity = cc.body.getLinearVelocity();
                    if (currentVelocity.dst2(0f, 0f) < 64f ||
                            Math.abs(currentVelocity.angleDeg(moveDir) - 180f) < 25f) {
                        Jade.renderer.particles.createParticle(CrossParticle.class, cc.getX(), cc.getY());
                        cc.body.applyLinearImpulse(lastDir.x, lastDir.y,
                                cc.getX(), cc.getY() + 6f, true);
                    }
                }
            }
            lastDir.set(moveDir);

            float awayRotation = Utils.lerpDeg(0.1f, entity.getR(), 0f);
            if (Math.abs(awayRotation) > 1f) {
                cc.body.applyAngularImpulse(400f * awayRotation, true);
            }
        }
    }

    @Override
    public boolean compare(IComparable other) {
        return false;
    }
}
