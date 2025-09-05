package sonnicon.jade.game;

public interface IPositionVelocity extends IPositionMoving {

    float getVelocityX();

    float getVelocityY();

    float getVelocityR();

    void setVelocity(float x, float y, float r);

    default void addVelocity(float x, float y, float r) {
        setVelocity(getVelocityX() + x, getVelocityY() + y, getVelocityR() + r);
    }

    // Only change on ticks, i won't integrate
    float getAccelerationX();

    float getAccelerationY();

    float getAccelerationR();
}
