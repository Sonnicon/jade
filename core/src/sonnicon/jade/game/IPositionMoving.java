package sonnicon.jade.game;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import sonnicon.jade.util.Utils;

public interface IPositionMoving extends IPosition {

    void moveTo(float x, float y, float r);

    default void moveTo(IPosition other) {
        if (other == null) {
            moveTo(Float.NaN, Float.NaN, Float.NaN);
        } else {
            moveTo(other.getX(), other.getY(), other.getR());
        }
    }

    default void moveTo(Vector3 other, float r) {
        moveTo(other.x, other.y, r);
    }

    default void moveTo(Vector2 other, float r) {
        moveTo(other.x, other.y, r);
    }

    default void moveBy(float x, float y, float r) {
        moveTo(getX() + x, getY() + y, Utils.normalizeAngle(getR() + r));
    }
}
