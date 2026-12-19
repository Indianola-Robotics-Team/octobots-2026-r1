package org.firstinspires.ftc.teamcode;

import static com.crossbotics.ftchelper.robot.Starting.*;

/**
 * Robot 1, version 1 (file 2 of 5): the NUMBERS, one section per part. A section's name is the part's
 * name in the robot configuration in CamelCase: "launcher_stop" reads LauncherStop.
 *
 * DEFAULT = "use the library's starting value" (the number in brackets in each comment). MEASURE =
 * "a number only our robot can give": INIT stops until we write it.
 * Change one only when you see the problem it fixes. Every setting, what it does and when to change it:
 * https://crossbotics.com/ftc-helper/docs/guides/tunables/ (start with "Find a setting by what you want").
 *
 * Tune on the robot with the tuning menu (PRACTICE profile: INIT, START, then hold GUIDE on gamepad 1
 * for 1 s): INIT lists every value that differs from this file, ready to copy back. This file stays the
 * record. The finders ("Tune and check", in the "Finders" group on the Driver Station) measure
 * the numbers and show the lines to copy here.
 */
public class Tunables {
    public static class Drive {                                        // a fixed name: always Drive
        public static double maxPower = DEFAULT;                       // top wheel power at events, 0 to 1 (1.0)
        public static double practiceMaxPower = DEFAULT;               // top wheel power in PRACTICE (the same as maxPower: full speed)
        public static double slowSpeed = DEFAULT;                      // top power with the slow trigger held (0.3)
        public static double strafeCorrection = 1.115;                 // strafing: more push sideways (Drive Tuner, power 0.5)
        // Strafing LEFT, if it slips more that way: Drive Tuner "Strafe left" test, then remove the // (not written = 1.115 both ways)
        // public static double strafeCorrectionLeft = 1.115;
        public static double turnKp = DEFAULT;                         // auto turns: push per degree off (0.012)
        public static double turnKd = DEFAULT;                         // auto turns: brake near the end (0.003)
        public static double moveMinPower = DEFAULT;                   // auto: least power that moves it (0.30)
        public static double slowDownIn = DEFAULT;                     // auto: slow down over at least the last N in of each move (0 = off; try 6)
        public static double turnMinPower = DEFAULT;                   // auto turns: least power while still off (0; Move Tuner)
        public static double turnToleranceDeg = DEFAULT;               // auto turns: done this close, in degrees (1.0; Move Tuner)
        public static double moveTurnScale = DEFAULT;                  // moveWithTurn: how hard it turns while it moves (0.60; Move Tuner)
        public static double moveMaxTurnPower = DEFAULT;               // moveWithTurn: most turn power (0.35; Move Tuner)
        public static boolean calibrated = true;                       // the Drive Tuner is done (auto needs it)
    }

    public static class Intake {                                       // "intake" in the configuration
        public static double inPower = DEFAULT;                        // power taking pieces in, 0 to 1 (1.0)
        public static double outPower = DEFAULT;                       // power pushing pieces out (0.7)
    }

    /**
     * The launcher stop (r1a): the flap in front of the launcher. PLACEHOLDERS: up and down are guesses, not
     * measured. Before the robot runs, find both with the Servo Finder (Tune and check) and write them here:
     * a wrong number can push the flap into the frame and strain the servo.
     */
    public static class LauncherStop {                                 // "launcher_stop" in the configuration
        public static double up = 0.715;                                 // Servo Finder (the team, 2026-12-18): flap up, blocks the POLLEN
        public static double down = 0.33;                               // Servo Finder (the team, 2026-12-18): flap down, POLLEN pass to the launcher
        public static double travelSec = 0.6;                          // PLACEHOLDER: a full 0-to-1 move, seconds. A shot waits this share of it for the flap to drop (0.2 of travel = 0.12 s here)
    }

    /**
     * The scoop on the intake end (r1a-scoop): two servos raise and lower it together. PLACEHOLDERS: up and down are
     * guesses, not measured. Find them with the Servo Finder on "scoop_left" (the second servo follows,
     * mirrored). If the two sides do not line up, set alsoTrim (added to the second servo only).
     */
    public static class Scoop {                                        // "scoop_left" + "scoop_right" in the configuration
        public static double up = 0.12;                                 // Servo Finder (the team, 2026-12-18): scoop raised (START, and X from down)
        public static double down = 0.63;                               // Servo Finder (the team, 2026-12-18): scoop lowered to the tiles (X from up)
        public static double travelSec = 0.6;                          // PLACEHOLDER: a full 0-to-1 move, seconds
        public static double alsoTrim = 0;                             // the second servo (scoop_right) only: raw position added, -0.2 to 0.2, so both sides meet
    }

    /**
     * The launcher stop's timing: our own section (no library part reads it; the tuning menu shows it).
     * Not in LauncherStop: every number there is a servo position.
     */
    public static class LauncherStopTiming {
        public static double holdDownSec = 1;                       // the team, 2026-12-18: after the last shot, the flap stays DOWN this long (the ball clears it). 0 = up at once. Too short: the flap hits the last ball
    }

    /** kP and kF are goBILDA's tested numbers for this robot (from their starter code); speedRpm is ours. */
    public static class Launcher {                                     // "launcher" in the configuration
        public static double speedRpm = 2500;                          // TeleOp and autos 2-3 shot speed (auto 1 has its own; goBILDA had 2679)
        // MEASURED (2026-12-06, Group Shot Tuner; 45 in 3% slower, 40 in between): 27 to 45 in. Only measured rows here.
        // Closer than 27 or farther than 45: the library continues the line of the two end rows by itself
        // (extendTableEnds), never past extendMaxRpm. The Driver Station then says "estimated".
        // Add a measured row at either end and the estimate moves with it: nothing else to work out.
        public static double[][] speedByDistance = {{26,2550},{30,2450},{31,2500},{37,2500},{43,2520},{51,2551},{64,2734}};
        public static boolean extendTableEnds = true;                  // continue the table past its first and last rows (library: false)
        public static double extendMaxRpm = 4800;                      // an estimate never asks more than this (the 6000 RPM motor with our 2-weight wheel)
        public static double stepRpm = 50;                             // speed change per D-pad press (library default 100)
        public static double readyBandRpm = 100;                       // "at speed" = this close to the target (library 60: at 3450 the wheel sat near 3429 and seldom fired)
        public static double distanceSmoothSec = 0.3;                  // ease the speed into each new camera distance (0 = off): its wobble no longer restarts READY
        public static boolean lockSpeedWhileFiring = true;            // a shot that waits keeps its speed (the camera's distance cannot move it)
        public static double idleRpm = DEFAULT;                        // speed between shots, 0 = stop (0)
        public static double shotIntervalSec = DEFAULT;                // least time between two shots (0.25)
        public static double shotDropRpm = DEFAULT;                    // a drop of more than this below the target = a shot (150). A ball takes ~230 off the 2-weight wheel at 2630 (Wobble Tuner 2026-11-21: Suggest says keep 150). Change it only when the R1 Wobble Tuner's result (after 5 shots) gives a shotDropRpm line
        // ballDropRpm: the speed ONE real ball takes off the wheel. Only the Flywheel Tuner and the Group Shot Tuner
        // use it (their pretend shot); shot counting keeps shotDropRpm. 230: Wobble Tuner, 2026-11-21, at 2630 RPM.
        public static double ballDropRpm = 230;
        public static boolean sprayEnabled = true;                     // RB tap, then press and hold: fires as fast as it can (no speed wait); also the last 5 s of TeleOp
        public static double maxFiringQueue = DEFAULT;                 // fire presses that may wait (4; 0 = no queue: a press during a shot is ignored)
        public static double ejectRpm = 600;                           // Y double-tap: the low speed that pushes one POLLEN out of the robot (library 600). Tune: just clears the robot
        public static double ejectFeedSec = 0.6;                       // Y double-tap: the feed wheels run only this long, so one POLLEN goes out (feedSec is 1.05). Tune: 2 come out = less, none = more
        public static double kP = 100;                                   // speed control: Flywheel Tuner 2026-12-05 (best PID: back at speed 0.34 s after a shot; was 10)
        public static double kI = 0.02;                                  // speed control: Flywheel Tuner 2026-12-05 (the smallest kI candidate won; it passed the spin-up, the low battery and the driving checks; was 0)
        public static double kD = 0;                                     // speed control: not used (Flywheel Tuner 2026-12-05: 0)
        public static double kF = 12.2008;                               // speed control: steady power, Flywheel Tuner 2026-12-05 (was 12.08)
        public static double nominalVolts = 13.0;                      // battery volts kF was found at (Flywheel Finder)
        public static boolean batteryCompensation = true;              // on: with kI 0, kF alone holds the speed, and kF's push changes with the battery (about 120 RPM a volt). Scales kF by nominalVolts / volts. Check READY on a full and a 12.2 V battery
        // TEST BRANCH (group-fire): how the speed is held, and what holding RB does.
        // speedControl: "PID" (the hub's own control, with kP kI kD kF above) or "BANG_BANG" (full power when slow,
        // a steady power near the speed, coast above it). Untuned bang-bang starts from kF; the Flywheel Tuner gives
        // its six bang... lines. Change it only after the Group Shot Tuner says which one scores. Back to today: "PID".
        public static String speedControl = "PID";
        // Bang-bang numbers (used only when speedControl = "BANG_BANG"): Flywheel Tuner 2026-12-05, best bang-bang
        // back at speed 0.27 s after a shot.
        public static double bangKs = 0.943;
        public static double bangKv = 0.0019129;
        public static double bangFullBelowRpm = 155;
        public static double bangCoastAboveRpm = 64;
        public static double bangHysteresisRpm = 43;
        public static double bangMaxPower = 1;
        // continuousOnHold: hold RB = aim, wait for READY, then feed all balls with no break (Continuous fire).
        // A tap = one ball, as before. Tap, then hold = SPRAY, as before. Back to the old hold (QUICK shots): false.
        public static boolean continuousOnHold = true;
        public static double continuousMaxSec = 5;                     // the most time one group feeds (library 3): 3 s fired only 3 of 4 balls (2026-12-06)
    }

    public static class Feeder {                                       // "feeder_left" and "feeder_right" in the configuration
        public static double power = DEFAULT;                          // both wheels' power, -1 to 1 (1.0); below 0 = both turn the other way
        public static double feedSec = 1.05;                        // the most time the wheels run per shot (0.4): none goes = more
        public static boolean stopOnShot = true;                       // stop the wheels when the flywheel sees the shot (not in SPRAY)
    }

    public static class Webcam1 {                                      // "Webcam 1" in the configuration (the Logitech camera)
        public static boolean liveView = true;                         // its picture on the Driver Station (menu > Camera Stream, in INIT), PRACTICE only
        public static double pitchDeg = 36;                            // tilted 35 degrees up (to see the HIVE): the aim uses the floor's angle. TODO measure the mount
    }

    public static class Aim {                                          // a fixed name: always Aim (the library's defaults for the rest)
        public static boolean aimOnFire = true;                        // RB with the HIVE in view: turn to it, then fire
        public static double aimOnFireSec = 0.5;                       // the most RB waits for that turn before it fires anyway
        public static double aimDriveSpeed = 0.5;                      // aim mode (right stick click): drive and strafe at this share of full speed (1 = full)
        public static double minTurnPower = 0.13;                      // the least turn power: 0.1 sometimes stopped ~2 deg short, 0.15 twitchy (2026-12-06; library 0)
        public static double toleranceDeg = 1.5;                       // aimed = within this many degrees (library 2): the CELL leaves less room from an angle
        public static boolean angleAim = false;                        // aim into the CELL's opening, not at its tags. OFF until tested on the robot (A in TeleOp turns it on to try; then set true here)
        public static double goalFrontIn = 3;                          // the opening is this far in front of the tags under it (from the field CAD)
        public static double cameraOffset = 0;                         // aim bias, degrees: + = the robot points more RIGHT. D-pad left/right change it 0.5 a press
    }
}
