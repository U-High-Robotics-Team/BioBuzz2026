/*
*   DO NOT MODIFY THIS FILE
*   This file exists as a reference for the standard way of creating a state machine opmode
*   Make a copy if you wish and modify that
*   DO NOT MODIFY THIS FILE
*/

package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.Servo;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.State;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;

@SuppressWarnings("unused")
@TeleOp(name = "Mk2Teleop", group = "Testing") // on the DS, opmodes are sorted by gorup, then name
public class Mk2Teleop extends OpMode {

    private ElapsedTime clock = new ElapsedTime();
    private MecanumDrive drive;
    private Localizer loc;
    private IntakeDriver intake;
    private TransferDriver transfer;
    private TurretDriver turret;
    private Pose2D target;
    private State currentState;
    private enum State {
        STOP,
        COLLECT,
        SPIN_UP,
        SHOOT,
        REVERSE
    }
    final Pose2D HIVE_LEFT = new Pose2D(DistanceUnit.MM, -350, 300, AngleUnit.RADIANS, 0);
    final Pose2D HIVE_RIGHT = new Pose2D(DistanceUnit.MM, -350, -300, AngleUnit.RADIANS, 0);
    final Pose2D NEAR_RIGHT_CORNER = new Pose2D(DistanceUnit.MM, -1600, -1600, AngleUnit.RADIANS, 0);
    final Pose2D NEAR_WALL_CENTER = new Pose2D(DistanceUnit.MM, -1600, 0, AngleUnit.RADIANS, 0);
    
    
    // Code to run ONCE when the driver hits INIT
    @Override
    public void init() {
        // Initialize the hardware variables.
        target = HIVE_RIGHT; //new Pose2D(DistanceUnit.MM,300,330,AngleUnit.RADIANS,0);
        loc = new Localizer(hardwareMap, "gbpoc");
        drive = new MecanumDrive(hardwareMap, loc);
        intake = new IntakeDriver(hardwareMap, "intake");
        transfer = new TransferDriver(hardwareMap, "transfer", "stopper");
        turret = new TurretDriver(hardwareMap, "turret", "flywheel");
        loc.setPosition(NEAR_RIGHT_CORNER);
        currentState = State.STOP;
        // Tell the driver that initialization is complete.
        telemetry.addData("Status", "Init OK");
    }

    // Code to run REPEATEDLY after the driver hits INIT, but before they hit START
    @Override
    public void init_loop() {
    }

    //Code to run ONCE when the driver hits START
    @Override
    public void start() {
        clock.reset();
    }

    // Code to run REPEATEDLY after the driver hits START but before they hit STOP
    // This is the main program loop
    @Override
    public void loop() {
        // read sensors here
        loc.update();
        Pose2D currentLoc = loc.getPosition();
        telemetry.addData("State",currentState);
        int currX = (int)currentLoc.getX(DistanceUnit.MM);
        int currY = (int)currentLoc.getY(DistanceUnit.MM);
        int theta = (int)currentLoc.getHeading(AngleUnit.DEGREES);
        String position = String.format("x=%6d  y=%6d  r=%6d", currX, currY, theta);
        telemetry.addData("Position",position);
        telemetry.addData("Angle to Target",turret.calc(currentLoc, target));

        double x = -gamepad1.left_stick_y;   // gamepad 'up' (-y) is robot +X
        double y = -gamepad1.left_stick_x;  // gamepad 'left' (-x) is robot +y
        double r = -gamepad1.right_stick_x; // gamepad 'left' (-x) is positive rotation
        boolean servoTrimLeft = gamepad1.dpad_left;
        boolean servoTrimRight = gamepad1.dpad_right;
        
        // STATE MACHINE START
        if (currentState == State.STOP){
            drive.move(x,y,r);
            intake.stop();
            transfer.stop();
            turret.stop();
            if(currY >0){
                target = HIVE_LEFT;
            } else if(currY <= 0) target = HIVE_RIGHT;
            turret.aim(currentLoc, target);
            turret.calc(currentLoc, target);
            if(gamepad1.a) {
                currentState = State.COLLECT;
                
            } else if(gamepad1.x) {
                currentState = State.SPIN_UP;
            } else if(gamepad1.dpad_down) loc.setPosition(NEAR_RIGHT_CORNER);

        } else if (currentState == State.COLLECT){
            drive.move(x, y, r);
            intake.run();
            transfer.run();
            if(currY >0){
                target = HIVE_LEFT;
            }
            else if(currY <= 0) target = HIVE_RIGHT;
            turret.aim(currentLoc, target);
            turret.calc(currentLoc, target);
            if(gamepad1.dpad_up){
                turret.resetTurretPos();
            }
            if(gamepad1.y) {
                currentState = State.STOP;
            } else if(gamepad1.x) {
                currentState = State.SPIN_UP;
            } else if(gamepad1.b) {
                currentState = State.REVERSE;
            }

        } else if (currentState == State.REVERSE) {
            
            drive.move(x,y,r);
            intake.reverse();
            transfer.reverse();
            if(currY >0){
                target = HIVE_LEFT;
            }
            else if(currY <= 0) target = HIVE_RIGHT;
            turret.aim(currentLoc, target);
            turret.calc(currentLoc, target);
            if(!gamepad1.b) {
                currentState = State.COLLECT;
            }

        } else if (currentState == State.SPIN_UP) {
            drive.move(x, y, r);
            intake.run();
            transfer.run();
            // TODO add any other needed parameters to this gate
            boolean turretReady = turret.startFlywheel();
            boolean aimed = turret.aim(currentLoc, target);
            boolean shootButton = gamepad1.right_trigger_pressed;
            boolean manualShootOverride = gamepad1.left_trigger_pressed;

            if (gamepad1.y) {
                currentState = State.STOP;
            } else if (turretReady && aimed && shootButton){
                currentState = State.SHOOT;
            } else if (manualShootOverride){
                currentState = State.SHOOT;
            } else if(gamepad1.a) {
                currentState = State.COLLECT;
            }

        } else if (currentState == State.SHOOT) {
            drive.move(x,y,r);
            intake.run();
            transfer.run();
            transfer.loadTurret();
            if(!gamepad1.right_trigger_pressed && !gamepad1.left_trigger_pressed) {
                currentState = State.SPIN_UP;
            }
        }
        // STATE MACHINE END
        if (servoTrimLeft) turret.servoTrim(-0.001);
        if (servoTrimRight) turret.servoTrim(0.001);
    }

    // Code to run ONCE after the driver hits STOP
    // Use to set safe shutdown position if needed, but keep it quick
    @Override
    public void stop() {
        drive.stop();
        intake.stop();
        transfer.stop();
        turret.stop();
    }
}