package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot.LogoFacingDirection;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot.UsbFacingDirection;
import com.crossbotics.ftchelper.core.Time;
import com.crossbotics.ftchelper.robot.Action;
import com.crossbotics.ftchelper.robot.Camera;
import com.crossbotics.ftchelper.robot.Drive;
import com.crossbotics.ftchelper.robot.Indexer;
import com.crossbotics.ftchelper.robot.Intake;
import com.crossbotics.ftchelper.robot.Launcher;
import com.crossbotics.ftchelper.robot.Positioner;
import com.crossbotics.ftchelper.robot.RobotDefinition;
import com.crossbotics.ftchelper.robot.Shape;
import com.crossbotics.ftchelper.tuning.Tunable;

/**
 * Robot 1, version 1a (file 1 of 5): WHAT is on the robot. A goBILDA Strafer chassis (mecanum wheels: it
 * also drives sideways), a fixed intake (no hinge and no corner spinners since r1a), tubing rollers, a
 * launcher stop (a servo flap in front of the launcher), a flywheel fed by two Gecko feed wheels, and a
 * Logitech webcam. POLLEN only. FRONT = the launcher (shots go up a front ramp).
 * Sizes and places in mm: forward, left, up from the chassis middle on the tiles, or from the shape it rides on.
 * "est." = an estimate (CAD or photos): measure ours. More: https://crossbotics.com/teams/8938-octobots/build/
 */
public class Robot extends RobotDefinition {
    public Positioner launcherStop;
    public Positioner scoop;
    public Intake intake;
    public Launcher launcher;
    public Camera camera;

    /** Spin the flywheel up right after START? A launching autonomous sets it true: the heavy wheel needs
     *  seconds to reach speed, so it must not start only when the first fire step begins. */
    public boolean spinAtStart = false;

    private boolean intakeOnForShots = false;   // the intake was off, and the shots turned it on
    private long lastFiringNanos = -1;          // the last loop the launcher fired (Time.nanos), -1 = not yet

    // Tunables.LauncherStopTiming.holdDownSec as it is now: with a change from the tuning menu, if any.
    private static double holdDownSec() {
        for (Tunable t : Tunable.all()) if (t.name().equals("LauncherStopTiming/holdDownSec")) return t.get();
        return Tunables.LauncherStopTiming.holdDownSec;
    }

    @Override
    protected void define() {
        // The drive: the Strafer's four 312 RPM motors and 104 mm GripForce mecanum wheels. Order: FL, FR, BL, BR.
        // The library reverses the left side (front_left, back_left): Tune and check > Motor Direction Check checks it.
        // "front_left" ... "imu" = names in the robot configuration (Driver Station), exactly.
        drive(Drive.mecanum("front_left", "front_right", "back_left", "back_right")
                .motor("gobilda-5203-312").wheel("gobilda-gripforce-mecanum-104").wheelMm(108.9)   // Drive Tuner, measured at power 0.5
                .wheelsAtMm(400, 336)   // track (left-right), wheelbase (front-back), wheel centres: est., measure ours
                // TODO check how our Control Hub is mounted: the way its logo and USB port face.
                .imu("imu", LogoFacingDirection.UP, UsbFacingDirection.BACKWARD));

        // The chassis box (length, width with the wheels, height) and the whole robot's height, mm. est.
        chassisMm(432, 440, 80);
        heightMm(305);

        // The intake, at the BACK: a 117 RPM motor. Since r1a it is fixed (no hinge, no deploy servo): it sits
        // where the old hinged arm came to rest (220°; 180 = level back). Its mount is 10 mm further forward than
        // the old hinge, so the robot is 18.0 in long, as in the CAD (octobots-2026 "R1 ball path", 2026-12-12).
        // The angle and the mount are still est.: measure them. (The scoop on the intake end is not drawn: we do not have its size.)
        // It has two shapes: each goes in a Java variable first; then looks(...) lists them.
        Shape intakeArm = Shape.arm().name("intake_arm").atMm(-110, 0, 150).sizeMm(95, 240, 15)
                .passive().range(219, 220).startAt(220).note("est.");   // 219: the simulator needs a range; it does not move
        // The main roller: soft tubing rollers, 90 and 60 mm, on a 240 mm shaft.
        Shape roller = Shape.roller("offset-tubing-90", "offset-tubing-60").name("roller").on("intake_arm")
                .atMm(88, 0, 0).lengthMm(240).soft().note("est.");
        // (The two corner spinners, 72 mm Boot-Wheels, are gone since r1a.)
        // "intake" = the motor's name in the robot configuration. Its numbers: Tunables.Intake.
        // onAtStart(): it runs in from START (TeleOp and autos): nothing has to fold it out first.
        intake = add(Intake.motor("intake").part("gobilda-5203-117").holds(4).onAtStart()
                .looks(intakeArm, roller));

        // The launcher stop (r1a): a servo lifts and drops a flap in front of the launcher. UP = it blocks the
        // POLLEN, so the running intake cannot push one into the launcher. DOWN = open: pieces pass to the feed
        // wheels. It is DOWN only while the launcher fires (or ejects); see everyLoop below.
        // "launcher_stop" = the servo's name in the robot configuration (TODO: confirm the name we used).
        // Its numbers: Tunables.LauncherStop (up, down, travelSec). optional(): the robot runs without it.
        launcherStop = add(Positioner.servo("launcher_stop").optional());

        // The scoop (r1a-scoop), on the intake end (the back): two servos, one on each side, raise and lower it together.
        // scoop_left is on the robot's LEFT side, as everywhere: seen from behind, the launcher end forward.
        // alsoServoReversed: the second servo faces the first (mirror mount), so it turns the other way;
        // the library reverses it for us. Both go to the same positions. X raises / lowers it (Controls.java).
        // "scoop_left" and "scoop_right" = the servos' names in the robot configuration (TODO: confirm).
        // Its numbers: Tunables.Scoop (up, down, travelSec, alsoTrim). optional(): the robot runs without it.
        // Not drawn in the simulator yet: we do not have its size from the CAD.
        scoop = add(Positioner.servo("scoop_left").alsoServoReversed("scoop_right").tunables("Scoop").optional());

        // The camera: a Logitech webcam on a USB port. "Webcam 1" = its name in the robot configuration.
        // goal(...): the HIVE it looks for (our alliance's, chosen in INIT). autoExposure(): at INIT it tries a few
        // brightness settings and keeps the one that sees the most AprilTags. The right stick click aims with it (Controls.java).
        // It comes BEFORE the launcher: speedFromDistance(camera) needs it made first.
        // A camera missing from the configuration is a warning at INIT, not a stop. Its numbers: Tunables.Webcam1.
        camera = add(Camera.webcam("Webcam 1").autoExposure().goal("BLUE SCORING", "RED SCORING"));

        // The launcher: one 96 mm wheel, left of the middle. Shots leave up the front ramp. Robot 1 shoots POLLEN only.
        // The feeder: two CR servos (goBILDA Speed servos set to spin), one on each side of the POLLEN. Each turns
        // 48 mm Gecko wheels. They squeeze the POLLEN between them and drive it into the flywheel.
        // alsoServoReversed: both get the same power, and the right one spins the other way (both shafts up).
        // They run for Tunables.Feeder feedSec per shot. tunables("Feeder"): one section for both servos.
        // Its shapes: the flywheel's sliding mount and the wheel riding on it; the two feed wheels.
        // Every feeder place is est.: measure ours.
        // "launcher", "feeder_left", "feeder_right" = names in the robot configuration. Numbers: Tunables.Launcher, .Feeder.
        // optional(): the robot runs without them.
        Shape launcherSlide = Shape.slide().name("launcher_slide").atMm(40, 40, 120).sizeMm(30, 30, 48)
                .passive().travelMm(20).note("est.");
        Shape flywheel = Shape.flywheel("gobilda-hogback-96").on("launcher_slide").atMm(0, 0, 48);
        // The feed wheels: 48 mm Gecko wheels (soft 15A) lying flat, stacked on each CR servo's shaft.
        // The simulator turns both with feeder_left; reversed() draws the right one spinning the other way.
        Shape leftFeedWheels = Shape.roller("gobilda-gecko-48-rex-15a").name("left_feed_wheels").atMm(30, 40, 100)
                .axis("up").lengthMm(40).note("est.");
        Shape rightFeedWheels = Shape.roller("gobilda-gecko-48-rex-15a").name("right_feed_wheels").atMm(30, -40, 100)
                .axis("up").lengthMm(40).reversed().note("est.");
        launcher = add(Launcher.flywheel("launcher", "gobilda-5203-6000").reversed()
                .feeder(Indexer.crServo("feeder_left").alsoServoReversed("feeder_right").part("gobilda-2000-speed")
                        .reversed() // Reversed
                        .tunables("Feeder").optional().looks(leftFeedWheels, rightFeedWheels))
                .feedWheelOutWith(intake)   // the intake pushing out turns both feed wheels backward too
                .speedFromDistance(camera)   // wheel speed from Tunables.Launcher speedByDistance and the camera's distance
                .spinAtStart()   // at speed from START and between shots, ready to fire (B switches it off)
                // No piece is fed until the launcher stop is DOWN and has had its travelSec to get there.
                // Only while a shot waits: else the flap is up on purpose, and "ready" (the autos' steady wheel,
                // the READY line) must not wait for it. (SPRAY does not wait for checks: its first piece may
                // meet the flap still dropping.)
                .requireReady("launcher stop down", () -> !launcher.isShooting()
                        || (launcherStop.isAt("down") && launcherStop.isDone()))
                .looks(launcherSlide, flywheel)
                .shotAngle(67));   // 67° up from the floor, out of the front: the printed A2 curved hood (octobots-2026 r1_shooter)

        // Parts that do not move: the tower in front of the launcher, and our ramp out of the front (est.).
        fixed(Shape.box("tower").atMm(88, 0, 40).sizeMm(48, 184, 264),
              Shape.box("ramp").atMm(180, 0, 200).sizeMm(120, 150, 10).tiltDeg(67));   // the A2 hood's exit, 67° up toward the front, like the shots (est. place)

        // At START: the launcher stop and the scoop go UP. A launching autonomous (spinAtStart) also starts the flywheel.
        // The library moves nothing in INIT (its safety choice): they move first at START.
        atStart(() -> Action.named("Launcher stop and scoop up")
                .then(() -> launcherStop.goTo("up"), () -> scoop.goTo("up"),
                      () -> { if (spinAtStart) launcher.spinUp(); }));

        // Every loop after START (never in INIT), while the launcher fires: a tap, the tap queue, hold RB (a group), SPRAY, an eject, or an
        // autonomous's fireAction. isShooting() stays true until the last queued shot is fed.
        // - The launcher stop is DOWN, and stays down Tunables.LauncherStopTiming.holdDownSec after the last
        //   shot (so it does not hit the ball on its way out); at all other times UP.
        // - The intake runs in, to push the POLLEN up to the feed wheels. If the driver had it off, it goes
        //   off again after the shots. Pushing out (LB double-tap) still wins.
        everyLoop(() -> {
            boolean firing = launcher.isShooting() || launcher.isEjecting();
            long now = Time.nanos();
            if (firing) lastFiringNanos = now;
            boolean holdDown = lastFiringNanos >= 0 && (now - lastFiringNanos) / 1e9 < holdDownSec();
            String want = firing || holdDown ? "down" : "up";
            if (!launcherStop.isAt(want)) launcherStop.goTo(want);
            if (firing && !intake.isRunning()) {
                intake.in();
                intakeOnForShots = true;
            } else if (!firing && intakeOnForShots) {
                intakeOnForShots = false;
                if (intake.isRunning() && !intake.isPushingOut()) intake.stop();
            }
        });
    }
}
