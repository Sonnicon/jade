package sonnicon.jade.util;

import sonnicon.jade.content.Content;
import sonnicon.jade.game.IPosition;
import sonnicon.jade.game.IPositionMoving;
import sonnicon.jade.world.World;

import java.util.Map;

public class Point implements IPositionMoving, ObjectPool.IPooledObject, IDebuggable {
    public float x, y, r;
    public World world;

    public Point() {

    }

    public static Point at(float x, float y) {
        return at(x, y, 0f, Content.world);
    }

    public static Point at(float x, float y, float r) {
        return at(x, y, r, Content.world);
    }

    public static Point at(float x, float y, float r, World world) {
        Point p = ObjectPool.obtain(Point.class);
        p.moveTo(x, y, r);
        p.world = world;
        return p;
    }

    public static Point at(IPosition position) {
        return at(position.getX(), position.getY(), position.getR(), position.getWorld());
    }

    @Override
    public void onObtained() {
        moveTo(Float.NaN, Float.NaN, Float.NaN);
    }

    @Override
    public void moveTo(float x, float y, float r) {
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
        return Content.world;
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
}
