package sonnicon.jade.util;

import sonnicon.jade.game.IPosition;
import sonnicon.jade.game.IPositionMoving;
import sonnicon.jade.world.World;

import java.util.Map;

public class Point implements IPositionMoving, ObjectPool.IPooledObject, IDebuggable, ICopyable {
	protected float x, y, r;
	protected World world;

	public static final Point NAN = new PointFinal();

	public Point() {

	}

	public static Point at(World world, float x, float y, float r) {
		Point p = ObjectPool.obtain(Point.class);
		p.moveTo(world, x, y, r);
		p.world = world;
		return p;
	}

	public static Point at(IPosition position) {
		return at(position.getWorld(), position.getX(), position.getY(), position.getR());
	}

	@Override
	public void onObtained() {
		moveTo(null, Float.NaN, Float.NaN, Float.NaN);
	}

	@Override
	public void moveTo(World world, float x, float y, float r) {
		this.x = x;
		this.y = y;
		this.r = r;
	}

	@Override
	public float getX() {
		return x;
	}

	@Override
	public float getY() {
		return y;
	}

	@Override
	public float getR() {
		return r;
	}

	@Override
	public World getWorld() {
		return world;
	}

	@Override
	public Map<Object, Object> debugProperties() {
		return Utils.mapFrom(
				"x", getX(),
				"y", getY(),
				"r", getR(),
				"world", getWorld()
		);
	}

	@Override
	public Point copy() {
		return Point.at(this);
	}

	protected static final class PointFinal extends Point {

		protected PointFinal() {
			this.x = Float.NaN;
			this.y = Float.NaN;
			this.r = Float.NaN;
			this.world = null;
		}

		@Override
		public void moveTo(World world, float x, float y, float r) {
			throw new RuntimeException();
		}
	}
}
