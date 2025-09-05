package sonnicon.jade.game.actions;

import sonnicon.jade.entity.Entity;
import sonnicon.jade.entity.components.world.CollisionComponent;
import sonnicon.jade.game.Clock;
import sonnicon.jade.game.IPositionVelocity;
import sonnicon.jade.game.collision.Collider;
import sonnicon.jade.game.collision.ColliderMoveSchedule;
import sonnicon.jade.game.collision.Collisions;
import sonnicon.jade.util.Utils;

import java.util.Map;

public class CollisionMoveAction extends Actions.Action implements ColliderMoveSchedule {
    public float aX, aY, aR, vX, vY, vR;

    protected float totalX, totalY, totalR;
    protected IPositionVelocity movable;
    protected Collider collider;

    public static final float DECELERATION_MULT = 2f;
    public static final float DECELERATION_CONST = 3f;
    public static final float MINIMUM_VELOCITY = 1f;

    public CollisionMoveAction set(Entity entity) {
        assert entity.hasComponent(CollisionComponent.class);
        return set(entity, entity.getComponent(CollisionComponent.class).collider);
    }

    public CollisionMoveAction set(IPositionVelocity movable, Collider collider) {
        this.movable = movable;
        this.collider = collider;

        setDuration(1f);
        return this;
    }

    @Override
    public void onStart() {
        Collisions.move(this);
        //todo dont interrupt?
        Actions.interruptClock();
        totalX = 0f;
        totalY = 0f;
        totalR = 0f;

        this.aX = movable.getAccelerationX();
        this.aY = movable.getAccelerationY();
        this.aR = movable.getAccelerationR();
        this.vX = movable.getVelocityX();
        this.vY = movable.getVelocityY();
        this.vR = movable.getVelocityR();

        float timeX = getInterpTime(vX, aX);
        float timeY = getInterpTime(vY, aY);
        boolean nanX = Float.isNaN(timeX);
        boolean nanY = Float.isNaN(timeY);

        float timeForReal;
        // Resolve NaN
        if (nanX) {
            if (nanY) {
                throw new RuntimeException("NaN length movement time.");
            } else {
                timeForReal = timeY;
            }
        } else {
            if (nanY) {
                timeForReal = timeX;
            } else {
                timeForReal = Math.min(timeX, timeY);
            }
        }

        if (Float.isInfinite(timeForReal)) {
            timeForReal = 10f;
        }

        setDuration(timeForReal);
    }

    @Override
    public void onFinish() {
        float tickNum = Clock.getTickNum();
        movable.moveBy(
                getDeltaX(tickNum) - totalX,
                getDeltaY(tickNum) - totalY,
                getDeltaR(tickNum) - totalR);

        float t = getProgressTicks(tickNum);
        float newVelX = getInterpVel(t, vX, aX);
        float newVelY = getInterpVel(t, vY, aY);
        float newVelR = getInterpVel(t, vR, aR);

        movable.setVelocity(
                Math.abs(newVelX) > MINIMUM_VELOCITY * 1.1f ? newVelX : 0f,
                Math.abs(newVelY) > MINIMUM_VELOCITY * 1.1f ? newVelY : 0f,
                Math.abs(newVelR) > MINIMUM_VELOCITY * 1.1f ? newVelR : 0f
        );

        Collisions.remove(this);

        if (!isZero(movable.getVelocityX()) || !isZero(movable.getVelocityY()) ||
                !isZero(movable.getAccelerationX()) || !isZero(movable.getAccelerationY())) {
            reschedule();
        }
    }

    @Override
    protected void onInterrupt() {
        onFinish();
    }

    @Override
    protected void onFrame() {
        float dx = getDeltaX(Clock.getTickNum());
        float dy = getDeltaY(Clock.getTickNum());
        float dr = getDeltaR(Clock.getTickNum());

        movable.moveBy(dx - totalX, dy - totalY, dr - totalR);

        totalX = dx;
        totalY = dy;
        totalR = dr;
    }

    @Override
    protected void onAlign() {
        onFrame();
    }

    @Override
    protected void onTick() {
    }

    protected void reschedule() {
        CollisionMoveAction cma = Actions.obtain(CollisionMoveAction.class);
        cma.set(movable, collider);
        then(cma);
    }

    @Override
    public Map<Object, Object> debugProperties() {
        return Utils.mapExtendFrom(super.debugProperties(),
                "entity", movable);
    }

    @Override
    public IPositionVelocity getMovable() {
        return movable;
    }

    @Override
    public float getDeltaX(float tickNum) {
        float t = getProgressTicks(tickNum);
        return getInterpPos(t, vX, aX);
    }

    @Override
    public float getDeltaY(float tickNum) {
        float t = getProgressTicks(tickNum);
        return getInterpPos(t, vY, aY);
    }

    @Override
    public float getDeltaR(float tickNum) {
        float t = getProgressTicks(tickNum);
        //todo test
        return getInterpPos(t, vR, aR);
    }

    protected float getInterpPos(float t, float v, float a) {
        float signedDecelerationConst = DECELERATION_CONST * Math.signum(isZero(v) ? a : v);

        if (DECELERATION_MULT == 0f) {
            return t * (v + t * (a - signedDecelerationConst) / 2f);
        } else {
            return (float) (v - v * Math.exp(-DECELERATION_MULT * t) + a * t);
        }
    }

    //todo deal with rotation properly in these
    //todo protected
    public float getInterpVel(float t, float v, float a) {
        if (isZero(v) && isZero(a)) {
            return 0f;
        }

        float signedDecelerationConst = DECELERATION_CONST * Math.signum(isZero(v) ? a : v);

        if (DECELERATION_MULT == 0f) {
            return v + (a - signedDecelerationConst) * t;
        } else {
            float prk = (a - signedDecelerationConst) / DECELERATION_MULT;
            return (float) (prk - (prk - v) * Math.exp(-t * DECELERATION_MULT));
        }
    }

    //todo protected
    public float getInterpTime(float v, float a) {
        if (isZero(v) && isZero(a)) {
            // not even moving
            return Float.NaN;
        }


        if (v * a > 0f || isZero(v)) {
            // Accelerating (infinity)
            return Float.POSITIVE_INFINITY;
        } else {
            // Decelerating
            float signedDecelerationConst = DECELERATION_CONST * Math.signum(isZero(v) ? a : v);
            if (DECELERATION_MULT == 0f) {
                if (isZero(a) && signedDecelerationConst == 0f) {
                    return Float.POSITIVE_INFINITY;
                }
                return (MINIMUM_VELOCITY * Math.signum(v + a) - v) / (a - signedDecelerationConst);
            }

            float fracTop = a - DECELERATION_MULT * MINIMUM_VELOCITY * Math.signum(v + a) - signedDecelerationConst;
            float fracBottom = a - DECELERATION_MULT * v - signedDecelerationConst;
            if (isZero(fracBottom)) {
                return Float.POSITIVE_INFINITY;
            }
            return (float) ((-1f / DECELERATION_MULT) * Math.log(fracTop / fracBottom));
        }
    }

    @Override
    public Collider getCollider(float tickNum) {
        return collider;
    }

    @Override
    public boolean isMoving() {
        return !interrupted && timeStart + duration > Clock.getTickNum() &&
                (!isZero(vX) || !isZero(aX) || !isZero(vY) || !isZero(aY) || !isZero(vR) || !isZero(aR));
    }

    private boolean isZero(float value) {
        return Math.abs(value) < 0.0001f;
    }
}