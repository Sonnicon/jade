package sonnicon.jade.game;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import sonnicon.jade.util.Utils;
import sonnicon.jade.world.World;

public interface IPositionMoving extends IPosition {

	default void moveTo(IPosition other) {
		if (other == null) {
			moveTo(null, Float.NaN, Float.NaN, Float.NaN);
		} else {
			moveTo(other.getWorld(), other.getX(), other.getY(), other.getR());
		}
	}

	void moveTo(World world, float x, float y, float r);

	default void moveTo(World world, Vector3 other, float r) {
		moveTo(world, other.x, other.y, r);
	}

	default void moveTo(World world, Vector2 other, float r) {
		moveTo(world, other.x, other.y, r);
	}

	default void moveBy(float x, float y, float r) {
		moveTo(getWorld(), getX() + x, getY() + y, Utils.normalizeAngle(getR() + r));
	}
}
