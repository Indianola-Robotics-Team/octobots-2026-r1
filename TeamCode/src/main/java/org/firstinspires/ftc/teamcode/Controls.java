package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.crossbotics.ftchelper.robot.ControlMap;
import com.crossbotics.ftchelper.robot.Pad;
import com.crossbotics.ftchelper.teleop.LibraryButtons;
import com.crossbotics.ftchelper.tuning.Tunable;

/**
 * Robot 1, version 1 (file 3 of 5): the BUTTONS, and the TeleOp. Like goBILDA's code, one driver does
 * everything on gamepad 1 ({@code oneDriver = true}):
 * - left stick drives and strafes (sideways), right stick X turns. LT: slow while held. Left stick
 *   click: reverse drive on/off (the intake end is the front). Right stick click: auto-aim on/off (the
 *   robot turns to the HIVE; it turns on only with the HIVE in view; move the turn stick to turn by hand).
 *   The gamepad buzzes when the aim is close. Field-centric: hold RT, then click the right stick (not vetted yet)
 * - the intake runs from START (it is fixed: no deploy since r1a). LB: intake on / off. Double-tap LB: push
 *   pieces out, until LB is tapped again (then it runs in). While the launcher fires it runs in anyway.
 * - the launcher stop (a flap) is down only while the launcher fires; up (blocking) at all other times
 * - X: the scoop (intake end) down / up (two servos move it together). It goes up at START
 * - the flywheel spins from START and stays at speed, ready. B: switch it off / on. Off, RB still fires:
 *   the wheel spins up, fires, and switches off again
 * - RB with the HIVE in view and auto-aim off: the robot turns to it quickly, then fires (Tunables.Aim.aimOnFire;
 *   not while it sprays: SPRAY never waits)
 * - RB fires one POLLEN: the two feed wheels squeeze it into the flywheel (it waits until the flywheel is at
 *   speed; hold RB to keep firing until you let go). Tap RB, then press and hold it: SPRAY, as fast as it can (no wait for the
 *   speed), until you let go. The last 5 s of TeleOp spray too (Tunables.Launcher.sprayEnabled)
 * - D-pad up/down: the speed trim +/- 1% (with the shot table; the trim stays when the camera finds or loses the goal)
 * - D-pad left/right: aim bias 0.5 degrees more left / right a press (Tunables.Aim.cameraOffset; for shots that
 *   land to one side). Each press is saved on the hub: it stays after a restart (a battery swap), autos too.
 *   INIT shows it under "Tuned on this robot". Write it in Tunables.java when it is right
 * - A: angle aim on/off. On (from START: Tunables.Aim.angleAim): from an angle, the aim turns a few degrees
 *   toward the front of the CELL, where its opening is (more up close). Straight on, no change
 * - Y, double-tap: eject one POLLEN out of the launcher at a low speed (Tunables.Launcher.ejectRpm): out of the robot, not a
 *   shot. The wheel slows down first (up to 3 s), then goes back to what it did
 * - Y, held 1/2 s: the camera's lighting test again (aim at a tag first). For a start with no tag in
 *   view. Up to 5 s, and the camera sees nothing until it is done
 * - both gamepads buzz at 1:00, 1:40 and 1:59 of TeleOp (1:00, 0:20 and 0:01 left)
 */
@TeleOp(name = "R1 TeleOp")
public class Controls extends ControlMap<Robot> {
    public static boolean oneDriver = true;

    // Always there: the library's buttons, on gamepad 1. Two are off on robot 1 (null = no button).
    @Override
    protected void libraryButtons(LibraryButtons lib, Pad g1, Pad g2) {
        lib.swapSticks(false);                   // left stick: drive and slide; right stick X: turn
        lib.slowToggle(null);                    // off: the left stick click is reverse drive (LT drives slowly, below)
        lib.fieldCentric(null);                  // off: field-centric is RT + right stick click (below)
        lib.pause(g1.back);                      // BACK: pause at the press; a tap goes on
        lib.resetForward(g1.back);               // BACK held 1 s: "forward" is where the robot faces now
        lib.debug(g1.start, g1.back);            // hold START, then press BACK: the debug lines
        lib.setPose(g1.start);                   // START held 1 s: set pose here (robots with odometry)
        lib.buttonMap(g1.guide);                 // GUIDE: the button map on the Driver Hub
        lib.tuningMenu(g1.guide);                // GUIDE held 1 s: the tuning menu (PRACTICE profile)
        lib.allianceInInit(g1.x, g1.b);          // in INIT: X = BLUE, B = RED
    }

    @Override
    protected void buttons(Robot robot, Pad g1, Pad g2) {
        biasSaveFailed = false;
        // The aim bias now, every loop: the code's number (Tunables.Aim.cameraOffset) + the D-pad's change
        // (saved on the hub) = the total the aim uses. + = right.
        robot.everyLoop(() -> {
            double code = aimBiasCode(), now = aimBiasNow();
            robot.show("Aim bias", String.format(java.util.Locale.US, "%+.1f %+.1f = %+.1f deg%s",
                    code, now - code, now, biasSaveFailed ? " NOT SAVED" : ""));
        });
        robot.launcher.fireOn(g1.rb);                                          // tap: one; hold: keep firing; tap, then hold: spray
        robot.launcher.speedOn(g1.dpadUp, g1.dpadDown);                        // D-pad up / down: the speed trim, 1% a tap
        g1.lb.tapOrDoubleTap(() -> {                                            // intake: tap on/off, double-tap out
            if (robot.intake.isPushingOut()) robot.intake.in();
            else robot.intake.toggle();
        }, robot.intake::out).says("intake on/off; double-tap: out until tapped");
        g1.x.press(() -> robot.scoop.goTo(robot.scoop.isAt("down") ? "up" : "down"))
                .says("scoop down / up");                                       // up at START; each press: the other one
        g1.b.toggle(robot.launcher).says("flywheel on/off (off: RB spins it up to fire)");   // off: RB spins up, fires, stops
        g1.leftStickButton.toggle(robot.reverseDriveMode()).rumble().says("reverse drive on/off");   // 2 buzzes = on
        g1.rightStickButton.toggle(robot.aimMode()).rumble().says("auto-aim on/off");   // stays off with no HIVE in view
        g1.rumbleWhenAimed();                                                   // buzz while the aim is close
        g1.rt.with(g1.rightStickButton, () -> driving().toggleFieldCentric())
                .says("field-centric on/off (not vetted)");                     // hold RT, then click the right stick
        g1.lt.slow();                                                           // LT: drive slowly while held
        g1.y.heldFor(0.5, robot.camera::relight).rumble()
                .says("camera: lighting test again (aim at a tag)");            // held: a bump does not blind it
        g1.y.doubleTap(robot.launcher.ejectAction()).says("eject one POLLEN, slowly (not a shot)");   // double-tap: a hold let go early must not eject
        g1.a.toggle(robot.aim().angleAimMode()).rumble().says("angle aim on/off (aim into the CELL's opening)");   // 2 buzzes = on
        g1.dpadLeft.press(() -> aimBias(-1)).rumble().says("aim bias: 0.5 deg more LEFT");    // shots land right: press left
        g1.dpadRight.press(() -> aimBias(+1)).rumble().says("aim bias: 0.5 deg more RIGHT");
        g1.rightStickY.free();                                                  // free: a stick, .use(...)
    }

    // The aim bias (Tunables.Aim.cameraOffset, live, 0.5 a step): -1 = aim more left, +1 = more right.
    // The aim turns until the goal sits cameraOffset degrees off in the picture (+ = to the left), so a
    // bigger number points the robot more to the RIGHT. The tuning menu shows and saves the same number.
    private static void aimBias(int direction) {
        for (Tunable t : Tunable.all()) {
            if (!t.name().equals("Aim/cameraOffset")) continue;
            if (direction > 0) t.increase(); else t.decrease();
        }
        // Saved on the hub in the background (the loop does not wait; two quick presses: the last one is saved).
        Tunable.saveAllInBackground(ok -> biasSaveFailed = !ok);
    }

    // The aim bias in use now (Tunables.Aim.cameraOffset, with any change from the D-pad or the tuning menu).
    private static double aimBiasNow() {
        for (Tunable t : Tunable.all()) if (t.name().equals("Aim/cameraOffset")) return t.get();
        return Tunables.Aim.cameraOffset;
    }

    // The aim bias written in the code (Tunables.Aim.cameraOffset), without the D-pad's saved change.
    private static double aimBiasCode() {
        for (Tunable t : Tunable.all()) if (t.name().equals("Aim/cameraOffset")) return t.defaultValue();
        return Tunables.Aim.cameraOffset;
    }

    // Set by the background save: true = the last aim bias was NOT saved (it is lost at a restart).
    private static volatile boolean biasSaveFailed = false;

    // Seconds LEFT when both gamepads buzz: 1:00, 1:40 and 1:59 into the 2:00 TeleOp.
    @Override
    protected double[] buzzAtSecondsLeft() {
        return new double[] {60, 20, 1};
    }
}
