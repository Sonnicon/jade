package sonnicon.jade.game.collision;

import sonnicon.jade.game.IPositionVelocity;

public interface ColliderMoveSchedule {
    IPositionVelocity getMovable();

    float getDeltaX(float tickNum);

    float getDeltaY(float tickNum);

    float getDeltaR(float tickNum);

    // If using multiple colliders, be careful with positions changing
    Collider getCollider(float tickNum);

    void interrupt(float tickNum);

    boolean isMoving();
}
