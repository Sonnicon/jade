package sonnicon.jade.game.actions;

import sonnicon.jade.game.Clock;
import sonnicon.jade.util.IDebuggable;
import sonnicon.jade.util.ObjectPool;
import sonnicon.jade.util.Utils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Map;

public class Actions implements Clock.IOnTick, Clock.IOnFrame, IDebuggable {
    public static final ArrayList<Action> actionsList = new ArrayList<>();
    private static final ArrayList<Action> newActions = new ArrayList<>();

    public static Actions actions;
    // Time of nearest interruption
    //todo move it to the clock
    public static float interruption = Float.POSITIVE_INFINITY;

    public static void init() {
        Clock.register(actions = new Actions());
    }

    @Override
    public void onAlign(float delta) {
        actionsList.forEach(Action::onAlign);
    }

    @Override
    public void onTick(float delta) {
        // Tick every action
        actionsList.forEach(Action::onTick);

        // Deal with interrupts and finishing
        Iterator<Action> iterator = actionsList.iterator();
        while (iterator.hasNext()) {
            Action action = iterator.next();
            if (action.interrupted) {
                iterator.remove();
                action.onInterrupt();
                action.freeRecursively();
            } else if (Clock.getTickNum() >= action.getTimeFinish()) {
                iterator.remove();
                action.onFinish();
                newActions.addAll(action.then);
                if (!action.then.contains(action)) {
                    action.free();
                }
            }
        }

        for (Action action : newActions) {
            action.timeStart = Clock.getTickNum();
            actionsList.add(action);
            action.onStart();
        }
        newActions.clear();

        if (Clock.getTickNum() >= interruption) {
            interruption = Float.POSITIVE_INFINITY;
        }
    }

    public static <T extends Action> T obtain(Class<T> type) {
        return ObjectPool.obtain(type);
    }

    public static float getEarliestTimeFinish() {
        return Math.min(interruption,
                (float) actionsList.stream().mapToDouble(Action::getTimeFinish).min().orElse(Float.MAX_VALUE));
    }

    @Override
    public Map<Object, Object> debugProperties() {
        return Utils.mapFrom(
                "actionList", actionsList,
                "getEarliestTimeFinish()", getEarliestTimeFinish());
    }

    @Override
    public void onFrame(float delta) {
        for (Action action : actionsList) {

            action.onFrame();
        }
    }

    //todo move these two to clock too
    public static void interruptClock(float tickNum) {
        interruption = Math.min(tickNum, interruption);
    }

    public static void interruptClock() {
        interruptClock(Clock.getTickNum());
    }

    // You are not allowed to keep or re-use these
    public abstract static class Action implements IDebuggable, ObjectPool.IPooledObject {
        public float timeStart;
        public float duration;
        public boolean interrupted = false;
        public ArrayList<Action> then = new ArrayList<>();

        protected abstract void onStart();

        protected abstract void onFinish();

        protected abstract void onInterrupt();

        protected abstract void onFrame();

        protected abstract void onAlign();

        protected abstract void onTick();

        public final Action setDuration(float duration) {
            this.duration = duration;
            return this;
        }

        public final float getProgressPercent(float tickNum) {
            return getProgressTicks(tickNum) / duration;
        }

        public final float getProgressTicks(float tickNum) {
            return tickNum - timeStart;
        }

        public final float getProgressPercent() {
            return getProgressPercent(Clock.getTickNum());
        }

        public final Action start() {
            Actions.newActions.add(this);
            interruptClock();
            return this;
        }

        public final void free() {
            then.clear();
            interrupted = false;
            ObjectPool.free(this);
        }

        public final float getTimeFinish() {
            return timeStart + duration;
        }

        public final Action then(Action action) {
            then.add(action);
            return action;
        }

        public final void then(Action... actions) {
            Arrays.stream(actions).forEach(Action::then);
        }

        public final void interrupt() {
            interrupt(Clock.getTickNum());
        }

        public final void interrupt(float tickNum) {
            assert interruption >= Clock.getTickNum();
            assert (Actions.actionsList.contains(this));
            interrupted = true;
            interruptClock(tickNum);
        }

        protected final void freeRecursively() {
            free();
            for (Action action : then) {
                action.freeRecursively();
            }
        }

        @Override
        public Map<Object, Object> debugProperties() {
            return Utils.mapFrom(
                    "timeStart", timeStart,
                    "duration", duration,
                    "interrupted", interrupted,
                    "then", then);
        }

        @Override
        public String toString() {
            return super.toString() + " (" +
                    Math.round(getProgressPercent() * 100f) + "% " +
                    (Math.round(getProgressTicks(Clock.getTickNum()) * 10f) / 10f) + "t)";
        }
    }
}
