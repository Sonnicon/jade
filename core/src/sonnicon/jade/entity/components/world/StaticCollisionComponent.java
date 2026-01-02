package sonnicon.jade.entity.components.world;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.Shape;
import sonnicon.jade.content.Content;
import sonnicon.jade.entity.Entity;
import sonnicon.jade.util.Point;
import sonnicon.jade.world.World;

import java.util.function.Consumer;

public class StaticCollisionComponent extends CollisionComponent {

    protected Point point = new Point();

    public StaticCollisionComponent() {
    }

    @Override
    public void addToEntity(Entity entity) {
        super.addToEntity(entity);

//        float angle = MathUtils.radDeg * -body.getAngle();
//        point.moveTo(getWorld(), body.getPosition(), Math.abs(angle) > 0.1f ? angle : 0f);
    }

    @Override
    public void moveTo(World world, float x, float y, float r) {
		if (body == null) {
			return;
		}
        body.setTransform(x, y, -r * MathUtils.degRad);
        point.moveTo(world, x, y, r);
    }

    @Override
    public StaticCollisionComponent setup(Shape shape, Consumer<CollisionComponent> setup) {
        return (StaticCollisionComponent) super.setup(shape, setup);
    }

    @Override
    public StaticCollisionComponent setup(BodyDef bd, FixtureDef fd, Consumer<CollisionComponent> setup) {
        return (StaticCollisionComponent) super.setup(bd, fd, setup);
    }

    @Override
    public float getX() {
        return point.getX();
    }

    @Override
    public float getY() {
        return point.getY();
    }

    @Override
    public float getR() {
        return point.getR();
    }

    @Override
    public World getWorld() {
        return point.getWorld();
    }
}
