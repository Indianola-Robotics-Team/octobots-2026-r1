# Octobots 2026-27, robot 1

The code for Indianola Robotics' (FTC team 8938) first robot of the BIOBUZZ season. It is the FTC SDK
(FtcRobotController 12.0) with our helper library, [ftc-helper-lib](https://github.com/crossbotics/ftc-helper-lib),
in the `ftc-helper-lib` folder (a git submodule). **Library version: v0.41.0** (`git submodule status`
shows it). The team's step-by-step pages (https://crossbotics.com/teams/8938-octobots/) match this version.

## Get it

```bash
git clone --recurse-submodules https://github.com/Indianola-Robotics-Team/octobots-2026-r1.git
```

Open the folder in Android Studio (Narwhal 3 Feature Drop or newer). Builds need JDK 21.

## The robot in five files

All in `TeamCode/src/main/java/org/firstinspires/ftc/teamcode/`:

| File | What it says |
| --- | --- |
| `Robot.java` | what is on the robot: each part's name in the robot configuration, its catalog part, how it looks and where it sits |
| `Tunables.java` | every number, one section per part |
| `Controls.java` | the buttons, and the TeleOp ("R1 TeleOp") |
| `Actions.java` | steps that use several parts (a steady wheel before an auto's shot); firing all is the library's `robot.launcher.fireAllAction()` |
| `autos/` | five autonomous programs: **R1 Right Corner: Launch, Park Right**, **R1 Right Wall: Launch, Park Right**, **R1 Left Wall: Wait, Launch, Park Left**, **R1 Left Corner: Wait for Tip, Launch, Park**, **R1 Basic Move** (below) |

How the library works: `ftc-helper-lib/docs/modules/robot.md`; short "how do I...?" answers:
`ftc-helper-lib/docs/cookbook.md`.

**Tune and check** (the library's own OpMode, TeleOp list, "Finders" group; no file in our code) has
every check and finder for this robot in one menu: D-pad up/down to pick, **A** to open, **START** to run;
STOP, then INIT, for the next one. For robot 1 it lists the **Hardware Check** (every device found, each
motor turns, the IMU), the **Motor Direction Check** (robot on a block: X = front left, Y = front right,
A = back left, B = back right; each wheel must roll toward the launcher, with our drive's directions from
`Robot.java`), the **Servo Finder** (the launcher stop's positions), the **Flywheel Finder** (the
launcher's kP..kF), the **Flywheel Tuner** (no balls: compares PID and bang-bang speed control, on a full and
a low battery), the **Feed Time Finder** (the feed wheels' `feedSec`, from test shots), the **Drive Tuner** (the wheel size and the strafe correction, for the autonomous), the **Shot Tuner** (the shot
table: the speed for each distance) and the **Group Shot Tuner** (real balls: groups of 4 at 27, 36 and 45 in
with the Flywheel Tuner's best settings; it says which one scores every ball). They show the lines to copy into `Tunables.java` or
`Robot.java`. No finder files of our own: the library has them all. The two new tuners are on this test
branch only: run them in the order of `doc/first-robot-test.md`.
The full first-time order, with what "pass" means at each step: the team pages' Part C,
"The first robot sessions" (https://crossbotics.com/teams/8938-octobots/robot/).
How: [Tuning](https://crossbotics.com/ftc-helper/docs/tuning/).

## Version 1

A goBILDA **Strafer** chassis (3209-0001-0007): four 312 RPM motors and 104 mm GripForce **mecanum**
wheels (wheels with small rollers at 45 degrees), so the robot can also **strafe** (drive sideways without
turning). On it: a fixed intake (r1a: no hinge and no deploy servo; it runs from START), Offset surgical tubing rollers (90 mm and 60 mm taking turns; r1a: no corner
spinners), a flywheel on a
sliding mount, a **launcher stop** (r1a: a servo flap in front of the launcher: UP blocks the POLLEN, so
the running intake cannot push one in; DOWN only while the launcher fires), a feeder (two **feed wheels**, one on each side of the POLLEN: Gecko wheels on two goBILDA
Speed servos set to spin, turning opposite ways; they squeeze each POLLEN into the flywheel), and a ramp that
sends shots out. Robot 1 handles **POLLEN only**.

**The FRONT is the launcher end** (since 2026-11-04): shots go up the ramp out of the front, and the
intake is at the back. Driving forward = launcher first. Device names: `front_left`, `front_right`,
`back_left`, `back_right` (the drive motors, with the launcher as the front), `imu`, `intake`,
`launcher_stop` (the launcher stop servo, r1a: confirm the name), `scoop_left` and `scoop_right` (the two
scoop servos on the intake end, r1a-scoop: confirm the names; left and right as the robot's own sides, launcher end
forward), `launcher`, `feeder_left` and `feeder_right` (the two feed wheel servos,
each a CONTINUOUS ROTATION SERVO in the configuration; they replace `feeder_wheel` and `feeder_arm`), `Webcam 1` (the Logitech webcam, on a USB port: add it
with Scan in the configuration; the right stick click turns auto-aim on and off, and RB turns to the HIVE before it fires). **A Control Hub set up with the old names**
(when the intake was the front): keep every wire in its port and swap the four drive names: old
`front_left` -> `back_right`, old `front_right` -> `back_left`, old `back_left` -> `front_right`, old
`back_right` -> `front_left`. Then run **Tune and check > Motor Direction Check**.

**Buttons (R1 TeleOp, one driver on gamepad 1):** left stick drive and strafe, right stick X turn; **LT
slow** (the further you pull it, the slower, like last season); **left stick
click reverse drive** on/off (the back is the front; two buzzes = on). Field-centric (forward = away from the
driver, not vetted yet): hold **RT**, then click the right stick. **LB** intake on/off,
double-tap LB pushes out until the next tap (both feed wheels turn backward too; the intake starts by itself
at START, and runs in while the launcher fires, even when switched off). The launcher stop is down while the
launcher fires (a tap, the tap queue, a held RB, SPRAY, an eject, an auto's shots) and up at all other times. The flywheel spins up at START and stays at speed. **B** switches it off and on; off,
**RB** still fires (it spins up, fires, and switches off again). **RB** (test branch, `continuousOnHold = true`):
a **tap** fires one POLLEN; **hold** = Continuous fire: the robot turns to the HIVE, waits until it is aimed
and the wheel is READY, then feeds every POLLEN with no break until you let go (letting go stops the feed at
once; no goal, not aimed or not READY: nothing feeds, and the screen says why); **tap, then press and hold**:
SPRAY, as fast as it can, also in the last 5 s. Back to the old hold (repeated quick shots): set
`continuousOnHold = false` in `Tunables.Launcher`. D-pad up/down flywheel speed
(50 RPM a press). **BACK** pauses
everything (again: go on). **GUIDE** shows this map (hold GUIDE 1 s after START, PRACTICE profile: the
tuning menu). **X**: scoop (intake end) down / up (r1a-scoop; it goes up at START). Both gamepads buzz at 1:00, 1:40 and 1:59.
**The shot table** (`Tunables.Launcher.speedByDistance`): only the 5 measured rows, 27 to 45 in
(`{27,2500},{32,2550},{35,2615},{41,2780},{45,2918}`). Closer than 27 or farther than 45, the library continues
the line of the two end rows by itself (`extendTableEnds = true`), never past `extendMaxRpm = 4800`; the
screen then says `estimated`. A new measured row at either end moves the estimate with it.
**Speed control** (`speedControl`): `"PID"`, as before. `"BANG_BANG"` is there to test; change it only when
the Group Shot Tuner says bang-bang scores better.
**Four pieces at most** (rule G407): nothing in the code stops the intake at 4 (`holds(4)` only tells
the simulator), so the driver taps **LB** (intake off) when the robot is full.

**Still estimates (marked "est." in Robot.java):** the Strafer's sizes (chassis box, track, wheelbase), the intake's place and angle (the robot is 18.0 in long, as in the CAD; the roller's tubing is soft in the simulator), the
flywheel slide, the ramp, the shot angle. Measure the robot and replace them.
**Still to find on the robot**, in this order:
1. **Tune and check > Hardware Check**: every device found, each motor and servo turns. Then
   **Tune and check > Motor Direction Check** (robot on a block): all four drive wheels roll toward the launcher.
2. How the Control Hub is mounted (`imu(...)` in Robot.java: the way its logo and USB port face).
   **Every servo, the first time (and after a new horn):** robot on a block, the servo's arm (horn) OFF or
   loose. In **Tune and check > Servo Finder**, choose the servo and press A: it goes to the middle (0.5) and
   holds. Put the arm on in the middle of the part's swing, tighten, and mark horn and shaft with a paint pen.
   Then press D-pad left once (a 0.01 step) and D-pad up a few times, and write down which way "bigger" moves the part (no servo standard:
   goBILDA says clockwise, but the mounting decides). Find each end in small steps until the part JUST
   touches; a humming servo is pushing: back off at once. Then save each position with A. Full steps:
   [A new servo part, step by step](https://crossbotics.com/ftc-helper/docs/tuning/03-servo-finder/#a-new-servo-part-step-by-step).
3. The launcher stop's positions with **Tune and check > Servo Finder** (`Tunables.LauncherStop`: `up`,
   `down`; now PLACEHOLDERS). `travelSec` is the time for a full 0-to-1 move: a shot waits
   `travelSec x (up - down)` for the flap to drop. Time the drop and divide by `up - down`.
   The scoop's positions the same way (`Tunables.Scoop`: `up`, `down`; now PLACEHOLDERS). Use the Servo
   Finder on `scoop_left`: `scoop_right` follows it, mirrored. Do not move one side alone with the scoop
   built: the two servos would fight. If the sides do not line up, set `alsoTrim` (scoop_right only).
   If both sides turn the wrong way, add `.reversed()` to the scoop in Robot.java. If they fight each
   other, change `alsoServoReversed` to `alsoServo`.
4. The flywheel's numbers with **Tune and check > Flywheel Finder** (`Tunables.Launcher` kP..kF: today goBILDA's).
   Then the feed wheels (`Tunables.Feeder`). First check the direction: set `feedSec` to 2, fire with no
   POLLEN, and watch both wheels pull in. Both pull out: add `.reversed()` to the feeder in Robot.java. One
   pulls out: change `alsoServoReversed` to `alsoServo`. Put `feedSec` back to `DEFAULT`. Then
   **Tune and check > Feed Time Finder**: LB spins the flywheel up, RB fires a test shot and times it. Fire 5 or
   more, from every place a POLLEN can sit (the farthest back more than once). Copy its
   `Tunables.Feeder: feedSec = ...` line. With `stopOnShot = true` the wheels stop at each shot, so `feedSec` is
   only the time limit.
5. The wheel size and the strafe correction with **Tune and check > Drive Tuner**, then `Tunables.Drive.calibrated = true` (until then the
   autonomous refuses to run).
6. The shot: its real launch angle and speed (see "The autonomous programs" below), then each start spot.
7. Every number marked "est." or GUESS in Robot.java (measure the robot), then remake the simulator's
   robot file (below).

## The autonomous programs

Five programs, all in `autos/`. The first four fire the four preloaded POLLEN into our HIVE, then park at a
corner of our LOADING ZONE without touching a wall (LEAVE 3 + PARK 5). Same routes for RED and BLUE, each
from its own wall (the field is turned, not mirrored). Right and left: as our drivers see them from our wall.
Every launch program turns to the goal with the camera first (`aimAtGoal`, 2 s at most), like the right stick
click in TeleOp, then fires from its start spot. The aim turns the robot a few degrees, so before the park
moves it turns back to its start heading (`turnTo(..., 0, ...)`): the moves were measured from that heading.
The intake runs from START (r1a: it is fixed), and the
launcher stop is down only while it fires. The mecanum wheels slide the
robot to the zone. PARK counts with any part of the robot over the zone's tape, so each one ends BESIDE
the zone, only its corner over the zone's corner: the zone stays free for our partner.

**Written like the auto builder writes them:** plain numbers in the steps, so the simulator's auto builder
(and crossbotics.com's path builder) can open each file ("Start from one of your autos"), show it on the
map, and change it. A straight move is a word: `forward(name, inches, power)`, `back(...)`, `left(...)`,
`right(...)`. A move at an angle is `move(name, inches, direction, power)`: the direction in degrees from
the robot's front, counterclockwise like every angle (90 = left, -90 = right; library v0.40.0 and later).
`moveWithTurn(name, inches, direction, heading, power)` turns while it drives (no time lost); its direction
and heading count from the START heading, counterclockwise too.

| Program | Place the robot | Shoots | Parks |
| --- | --- | --- | --- |
| **R1 Right Corner: Launch, Park Right** (`RightCornerLaunchAndPark.java`) | right of centre on our wall: the **back-left corner touching our wall, 20.5 in from the right-hand wall**, turned to heading 37.8 so the **front (the ramp) points at our HIVE's up CELL** | at once, at the shot table's speed for the camera's distance | the zone's right corner, facing left (it turns while it drives) |
| **R1 Right Wall: Launch, Park Right** (`RightWallLaunchAndPark.java`) | **back on the right wall, the 3rd tile out from our wall, centred in it**, front facing the HIVE | at once, at the usual speed (`speedRpm`) | the zone's right corner, facing left |
| **R1 Left Corner: Wait for Tip, Launch, Park** (`LeftCornerWaitLaunchAndPark.java`) | **in the left corner, turned so its back corner points into the field's corner** (it touches both walls), heading -44.7, **the front (the ramp) pointing at the HIVE's left CELL**. The LOADING ZONE is just to its right | when the camera sees the up CELL (after our partner tips the HIVE; no time limit), at the shot table's speed for its distance (about 64 in). No tip: no shots | 12 in out of the corner, turning to face right: its corner over the zone's left corner |
| **R1 Left Wall: Wait, Launch, Park Left** (`LeftWallWaitLaunchAndPark.java`) | **back on the left wall, the 3rd tile out**, front facing the HIVE, **0.6 in off centre toward the field's centre line** (centred, it would overlap the FLOWER on that wall by 0.4 in) | after **15 s**, at the usual speed (`speedRpm`) | the zone's left corner, facing right |

**R1 Basic Move** (`BasicMove.java`): no shots. For a match where we only need to get out of our partner's
way, or into the park area. In INIT, choose with the D-pad (up/down = the line, left/right = change it):

- **Start delay:** 0 to 25 s, the wait after START.
- **Distance (in):** 0 to 96, in 1 in steps (24 at the start).
- **Direction (deg):** the way to drive, from the robot's front, in 5 degree steps: **0 = forward,
  90 = LEFT, -90 = RIGHT, 180 = back**. The INIT screen shows this reminder and the direction in words
  ("Direction now: drives about forward-left"). The robot does not turn.

Tap left/right for one step. Hold it to step fast. To change the step sizes, edit `DISTANCE_STEP_IN` and
`DIRECTION_STEP_DEG` in `BasicMove.java`.

Place the robot so that the one straight line takes it where it must go. Measure the line on the field first.
`simulator/scenarios/r1-basic-move.sim` checks it.

**Why the left corner one waits for the camera:** from the left, the CELL that faces us is the DOWN one
until the HIVE tips. Its tags then read upside down, so the camera does not take it as the goal. When our
partner's shots tip the HIVE, the tags read right side up, the camera sees the goal, and the robot aims and
fires. It keeps the last 4 s for the park (`parkWithSeconds(4)`): a late tip cuts the shots short, not the
park. `r1-auto-left-corner.sim` (tip after 4 s: all four fired, parked) and `r1-auto-left-corner-no-tip.sim`
(no tip: no shots, still parked) check it.

**Why the left one waits:** from the left, the HIVE's CELL on our side is the DOWN one at the start. Our
partner's shots from the right tip the HIVE; then the CELL on the left is up and open to us. Run it only
with a partner that scores first. Two of our programs can share the zone: one parks right, one left.

**Why the ramp is 75 degrees** (the plan; the built ramp is 53, measured 2026-10-27): from tile 3 on a
side wall, the up CELL is only about 40 in away. A 65 degree shot that reaches the opening's height there
is still going up, at any speed (the simulator: 0 of 4 from 1500 to 2275 RPM). At 75 degrees it comes down
into it. The simulator (realistic scatter, the exit speed half the wheel's rim speed), from the start
spots: auto 1 4 of 4 at 2500 to 2550 RPM, autos 2 and 3 4 of 4 at 2300 to 2350 RPM. Each auto now fires two, bumps, and fires
the last two with `robot.launcher.fireAction(2)`: the speed comes from the shot table and the camera's
distance, as in the TeleOp (`Tunables.Launcher.speedByDistance`).

**Routes** (after firing; the intake is pushed over during the first move):
- **Right Corner:** slide 9.4 in straight away from our wall (clear of our FLOWER), then 74.5 in to the
  zone's right corner, turning to face left on the way.
- **Right Wall:** 48.5 in off the wall (at 53 degrees: forward and to the left), then 60 in (at 10 degrees)
  past the HIVE's frame to the zone's right corner.
- **Left Wall:** wait 15 s first; after firing, 8 in forward (clear of the FLOWER), then 42.3 in to the
  zone's left corner. `parkWithSeconds(6)`: the park takes about 4 s, and the rest of the time goes to the
  four shots (each waits for a steady wheel: `Actions.steadyWheel`).

**Check them** (from the `ftc-helper-lib` folder): `r1-auto.sim` (Right Corner), `r1-auto-right.sim`,
`r1-auto-left.sim` (`./gradlew :sim:scenario -Pfile=../simulator/scenarios/r1-auto.sim`, and so on). Each
checks the start spot, four fired, the intake pushed over while it drives off the wall, no bumps, and the
end pose (beside the zone at its corner, the heading), and prints the shot verdicts and points: 4 of 4 clean
in all three. The left one first drops four POLLEN into the up CELL, to tip the HIVE like our partner would.

**Measure on the robot before trusting them:**
1. The shot: film a shot from the side next to a tape measure. Launch angle (degrees up from the
   floor) and exit speed (inches per second). Put the angle in Robot.java (`shotAngle(up)`),
   remake the robot file, and run the hit rate from each start spot (simulator page: Hit rate).
2. Then the speeds: the autos use the TeleOp's shot table (`Tunables.Launcher.speedByDistance`). If a
   start spot shoots long or short, fix the table row for that distance.
3. That the four preloads fire with the intake running and the launcher stop dropping for each shot.
4. The drive: the Drive Tuner (Tune and check) first (the inches are only right on a tuned robot), then
   check each end spot: at least 2 in from the wall, its corner over the LOADING ZONE. If not, open the auto
   in the auto builder, drag its end point, and paste the Java back.
5. Our partner robot must not start or park in the same places.

## Update the library

The project uses ONE exact library version (the submodule). The library has a release about once a
week; we update after an event or in a calm week, never the week before an event. The docs on
crossbotics.com follow the newest release (docs fixes go live between releases), so they can be a
little ahead of our version: `git submodule status` says which one we have, and `ftc-helper-lib/docs`
is the copy for it. Read the new version's notes first (its GitHub release, or the CHANGELOG): each
version says what (if anything) to change. Step by step: the team pages' Part D, "Keep the library up
to date".

```bash
git -C ftc-helper-lib fetch --tags
git -C ftc-helper-lib checkout v0.30.0        # the new version's tag (an example)
./gradlew :TeamCode:assembleDebug             # build; fix what the CHANGELOG says
```

Then, from the `ftc-helper-lib` folder, remake the robot file and run the check (both below). Commit
(`git add ftc-helper-lib TeamCode simulator README.md`), install on the robot and test it there:
the Robot Controller app must be built and installed again for the robot to get the new library.
Teammates then run `git pull` and `git submodule update`.

## The simulator

**The easy way, in Android Studio:** pick **Simulator** or **Simulator tests** in the list next to the
green Run button, then click Run. (Not in the list? The library adds them at the first Gradle sync:
close the project and open it again.) **Simulator** opens the simulator: go to http://localhost:8780 and pick
"R1 TeleOp". **Simulator tests** runs all the tests below. The red Stop button stops it.

`simulator/robot.properties` is made again from Robot.java each time the simulator starts. The numbers
that are still MEASURE in Tunables.java get stand-ins there (simulator only: the real robot still stops
at INIT). The same from the Terminal, in the `ftc-helper-lib` folder:

Check it (size rules, the intake drops at START, picks up a POLLEN, fires it):

```bash
./gradlew :sim:scenario -Pfile=../simulator/scenarios/r1-v1.sim
```

The buttons added for meet 1 (reverse drive, the field-centric pair, SPRAY):

```bash
./gradlew :sim:scenario -Pfile=../simulator/scenarios/r1-buttons.sim
```

and the three autonomous programs (each fires all four, then parks in the LOADING ZONE):

```bash
./gradlew :sim:scenario -Pfile=../simulator/scenarios/r1-auto.sim
./gradlew :sim:scenario -Pfile=../simulator/scenarios/r1-auto-right.sim
./gradlew :sim:scenario -Pfile=../simulator/scenarios/r1-auto-left.sim
```

No launcher stop servo on the robot yet? Nothing to change: `launcher_stop` is `optional()` in `Robot.java`.
Leave it out of the robot configuration: INIT says it is off, and the launcher fires without waiting for it.
When the servo is on, add it to the configuration and run the **Servo Finder** (Tune and check): write its
`up` and `down` in `Tunables.LauncherStop` (the numbers there now are placeholders). `r1-no-launcher-stop.sim`
checks this (`set device launcher_stop missing`); `r1-launcher-stop.sim` checks that the flap is down only
while the launcher fires, and that the intake runs while it fires.

The scoop (r1a-scoop) is `optional()` too: with no `scoop_left` and `scoop_right` in the configuration, X does
nothing. `r1-scoop.sim` checks that X lowers and raises it, with `scoop_right` mirrored; `r1-no-scoop.sim`
checks that the robot runs without it. `r1-scoop-finder.sim` checks that the Servo Finder moves both scoop servos
together. In an auto (and in the auto builder's action list): `Actions.lowerScoop(robot)` and
`Actions.raiseScoop(robot)`. Each waits until the scoop should be there (`travelSec`, 2 s at most).

```bash
./gradlew :sim:scenario -Pfile=../simulator/scenarios/r1-no-launcher-stop.sim
```

No feeder on the robot? The feeder is `optional()` too: leave `feeder_left` and `feeder_right` out of the
robot configuration. INIT says it is off, the flywheel still spins, and RB feeds nothing. `r1-no-feeder.sim`
checks this (`set device feeder_left missing`, `set device feeder_right missing`).

The feed wheels: `r1-feed-wheels.sim` (one RB, one POLLEN; both wheels run, then stop).

The test branch's fire modes and tuners (Where: a terminal, in the `ftc-helper-lib` folder; run each file on
its own, with `-PnoFromRobot`, so the robot file stays as it is):

```bash
./gradlew -PnoFromRobot :sim:scenario -Pfile=../simulator/scenarios/r1-fire-hold-group.sim
```

The same for `r1-fire-tap-one.sim` (a tap is one POLLEN), `r1-fire-no-goal.sim` (no goal: no group),
`r1-fire-tap-hold-spray.sim` (tap, then hold: SPRAY), `r1-table-ends.sim` (the table's ends: no estimate closer
than 26 in, because the first rows' speed falls), `r1-bang-bang-start.sim` (bang-bang from START with a real hub's
speed reading), `r1-flywheel-tuner.sim` and `r1-group-shot-tuner.sim` (nothing moves in INIT; any button stops
them), and `r1-group-shot-tuner-intake.sim` (the Group Shot Tuner runs our `everyLoop` code while it shoots: the
launcher stop goes down and the intake runs for the shot, then stops).

Drive it in a browser (then open http://localhost:8780 and pick "R1 TeleOp"):

```bash
./gradlew :sim:run -PteamCode=../TeamCode
```
