package sonnicon.jade.entity.components.world;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.Shape;
import sonnicon.jade.entity.Entity;
import sonnicon.jade.game.Clock;
import sonnicon.jade.game.IPosition;
import sonnicon.jade.generated.EventTypes;
import sonnicon.jade.util.Point;

import java.util.function.Consumer;

public class DynamicCollisionComponent extends CollisionComponent implements Clock.IOnFrame {

	protected float prevX;
	protected float prevY;
	protected float prevR;

	public DynamicCollisionComponent() {
	}

	@Override
	public DynamicCollisionComponent setup(Shape shape, Consumer<CollisionComponent> setup) {
		return (DynamicCollisionComponent) super.setup(shape, setup);
	}

	@Override
	public DynamicCollisionComponent setup(BodyDef bd, FixtureDef fd, Consumer<CollisionComponent> setup) {
		return (DynamicCollisionComponent) super.setup(bd, fd, setup);
	}

	public DynamicCollisionComponent setType(BodyDef.BodyType type) {
		body.setType(type);
		return this;
	}

	@Override
	public float getX() {
		if (body == null) {
			return Float.NaN;
		}
		return body.getWorldCenter().x;
	}

	@Override
	public float getY() {
		if (body == null) {
			return Float.NaN;
		}
		return body.getWorldCenter().y;
	}

	@Override
	public float getR() {
		if (body == null) {
			return Float.NaN;
		}
		float angle = MathUtils.radDeg * -body.getAngle();
		if (Math.abs(angle) < 0.1f) {
			return 0f;
		}
		return angle;
	}

	@Override
	public void addToEntity(Entity entity) {
		super.addToEntity(entity);
		Clock.register(this);
	}

	@Override
	public void removeFromEntity(Entity entity) {
		super.removeFromEntity(entity);
		Clock.unregister(this);
	}

	@Override
	public void onFrame(float delta) {
		if (body == null) {
			return;
		}

		if (body.isAwake()) {
			entity.events.handle(EventTypes.EntityMoveEvent.class, entity, Point.at(getWorld(), prevX, prevY, prevR), entity);
		}

		prevX = getX();
		prevY = getY();
		prevR = getR();
	}
}
