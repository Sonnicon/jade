package sonnicon.jade.entity.components.world;

import com.badlogic.gdx.physics.box2d.*;
import sonnicon.jade.content.Content;
import sonnicon.jade.entity.Entity;
import sonnicon.jade.entity.components.Component;
import sonnicon.jade.game.IPosition;
import sonnicon.jade.game.IPositionMoving;
import sonnicon.jade.generated.EventTypes;
import sonnicon.jade.util.Point;
import sonnicon.jade.world.World;

import java.util.function.Consumer;

// The idea here is that we can have dynamic objects fully backed by box2d, but back static ones ourselves to avoid JNI
// This abstraction feels rough though
public abstract class CollisionComponent extends Component implements IPositionMoving {
	public Body body;
	public BodyDef bodyDef;
	public FixtureDef fixtureDef;
	public Fixture fixture;
	public Consumer<CollisionComponent> setup;

	private static final BodyDef DEFAULT_BODY_DEF = new BodyDef();
	private static final FixtureDef DEFAULT_FIXTURE_DEF = new FixtureDef();

	static {
		DEFAULT_FIXTURE_DEF.density = 1f;
		DEFAULT_FIXTURE_DEF.friction = 0.3f;
		DEFAULT_FIXTURE_DEF.restitution = 0.4f;
	}

	protected static final EventTypes.EntityMoveEvent ENTITY_MOVE_EVENT = (A, B, C) -> onEntityMove(A, C, B);


	public static void onEntityMove(Entity entity, IPosition from, IPosition to) {
		if (from.getWorld() != to.getWorld() || from.getWorld() == null) {
			CollisionComponent component = entity.getComponentFuzzy(CollisionComponent.class);
			if (from.getWorld() != null) {
				from.getWorld().physicsWorld.destroyBody(component.body);
				component.fixture = null;
				component.body = null;
			}
			if (to.getWorld() != null) {
				component.body = to.getWorld().physicsWorld.createBody(component.bodyDef);
				component.fixture = component.body.createFixture(component.fixtureDef);
				if (component.setup != null) {
					component.setup.accept(component);
				}
			}
		}
	}

	public CollisionComponent() {
	}

	//todo this is all a mess
	public CollisionComponent setup(Shape shape, Consumer<CollisionComponent> setup) {
		DEFAULT_FIXTURE_DEF.shape = shape;

		return setup(DEFAULT_BODY_DEF, DEFAULT_FIXTURE_DEF, setup);
	}

	public CollisionComponent setup(BodyDef bd, FixtureDef fd, Consumer<CollisionComponent> setup) {
		this.bodyDef = bd;
		this.fixtureDef = fd;
		this.setup = setup;
		return this;
	}

	public CollisionComponent setDamping(float linear, float angular) {
		body.setLinearDamping(linear);
		body.setAngularDamping(angular);
		return this;
	}

	@Override
	public void addToEntity(Entity entity) {
		super.addToEntity(entity);
		entity.events.register(ENTITY_MOVE_EVENT);
		entity.setCollisionProvider(this);
		onEntityMove(entity, Point.NAN, entity);
	}

	@Override
	public void removeFromEntity(Entity entity) {
		super.removeFromEntity(entity);
		entity.setCollisionProvider(new Point());
		onEntityMove(entity, entity, Point.NAN);
		entity.events.unregister(ENTITY_MOVE_EVENT);
	}

	@Override
	public void moveTo(World world, float x, float y, float r) {
		if (body != null) {
			body.setTransform(x, y, r);
		}
	}

	@Override
	public abstract float getX();

	@Override
	public abstract float getY();

	@Override
	public abstract float getR();

	@Override
	public World getWorld() {
		//todo
		return Content.world;
	}
}
