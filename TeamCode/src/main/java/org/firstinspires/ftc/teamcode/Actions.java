package org.firstinspires.ftc.teamcode;

import com.crossbotics.ftchelper.core.Time;
import com.crossbotics.ftchelper.robot.Action;
import java.util.function.BooleanSupplier;

/** Robot 1, version 1 (file 4 of 5): steps that use several parts together. */
public class Actions {

    /**
     * Waits until the flywheel has stayed READY for {@code steadySec} seconds in a row. For an autonomous,
     * before it fires: the wheel speeds up from 0 at START and passes through READY on its way up, then
     * goes on too fast for a moment (the first shot went long). In TeleOp it spins all the time, so it is
     * already steady. Give the step a time limit: {@code .action(Actions.steadyWheel(robot, 0.75), 4)}.
     */
    public static Action steadyWheel(Robot r, double steadySec) {
        BooleanSupplier steady = new BooleanSupplier() {
            private long readySince = -1;   // when READY started (Time.nanos), -1 = not READY now
            @Override public boolean getAsBoolean() {
                if (!r.launcher.isReady()) { readySince = -1; return false; }
                if (readySince < 0) readySince = Time.nanos();
                return (Time.nanos() - readySince) / 1e9 >= steadySec;
            }
        };
        return Action.named("Steady wheel")
                .then(r.launcher::spinUp)
                .waitUntil("the wheel READY for " + steadySec + " s", steady, 10);
    }

    /**
     * Raises the scoop (on the intake end) (r1a-scoop) and waits until it should be up (Tunables.Scoop.travelSec, 2 s at
     * most). In the auto builder: an action, {@code Actions.raiseScoop(robot)}. No scoop servos on the robot:
     * it is done at once.
     */
    public static Action raiseScoop(Robot r) {
        return Action.named("Raise scoop")
                .then(() -> r.scoop.goTo("up"))
                .waitUntil("the scoop up", r.scoop::isDone, 2);
    }

    /**
     * Lowers the scoop (on the intake end) (r1a-scoop) and waits until it should be down (Tunables.Scoop.travelSec, 2 s at
     * most). In the auto builder: an action, {@code Actions.lowerScoop(robot)}.
     */
    public static Action lowerScoop(Robot r) {
        return Action.named("Lower scoop")
                .then(() -> r.scoop.goTo("down"))
                .waitUntil("the scoop down", r.scoop::isDone, 2);
    }
}
