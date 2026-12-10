package org.firstinspires.ftc.teamcode;

import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import com.qualcomm.robotcore.hardware.HardwareMap;


public class TurretDriver {
    
    private MotorSpeedController flywheelMotor;
    private ServoMotorController servoMotor;
    private double currentRPM;
    final double FLYWHEEL_RPM = 3750; // TODO figure out correct RPM value
    final double FLYWHEEL_TOLERENCE = 0.05;  // percent
    final double AIM_TOLERANCE = 0.01;  // radians
    final Pose2D FIELD_CENTER = new Pose2D(DistanceUnit.MM, 0, 0, AngleUnit.RADIANS, 0);

    public TurretDriver(HardwareMap hm, String servoName, String flywheelMotorName) {
        this.flywheelMotor = new MotorSpeedController(hm, flywheelMotorName, 6000);
        this.servoMotor = new ServoMotorController(hm, servoName);
        this.flywheelMotor.setDirection(-1);
        //this.servoMotor.runServoTurret(true); // takes a double from 0.0 to 1.0, our servos max turn is 1800 degrees,
                                   // so every 0.2 is 360 degrees
                                   // 205 - 70 gear ratio (2.9286)
    }
    
    public void resetTurretPos(){
        servoMotor.goHome();
    }

     public double calc(Pose2D currentPos, Pose2D target){
        double deltaX = target.getX(DistanceUnit.MM) - currentPos.getX(DistanceUnit.MM);
        double deltaY = target.getY(DistanceUnit.MM) - currentPos.getY(DistanceUnit.MM);
        double hype = Math.sqrt((Math.pow(deltaX, 2) + Math.pow(deltaY, 2)));
        double aimAngle = 0; 
        if(deltaX < 0 && deltaY > 0){
            aimAngle = Math.asin(deltaY/hype);
        }else if(deltaX > 0 && deltaY < 0){
            aimAngle = Math.acos(deltaX/hype);
        }else{
            aimAngle = Math.atan((deltaY)/(deltaX));
        }
        double desiredPos = aimAngle - currentPos.getHeading(AngleUnit.RADIANS);
        // 0 = 0 radians, 1 = 2*pi radians
        // TODO convert angle in radians to servo range
        // servoMotor.setPosition(desiredPos);
        return aimAngle*57.3;
    }

    public boolean aim(Pose2D currentPos, Pose2D target){
        double aimAngle = 0;  // radians
        // TODO math! find angle in radians between currntPos and target
        double desiredPos = 0; // 0 = 0 radians, 1 = 2*pi radians
        // TODO convert angle in radians to servo range
        servoMotor.setPosition(desiredPos);
        boolean aimed = Math.abs(servoMotor.getPosition() - desiredPos) < AIM_TOLERANCE;
        return aimed;
    }

    public void turnTo(double degrees){
        //TODO finish turnTo method
        if (degrees > 360){
            degrees = 360;
        }
        if (degrees < 0){
            degrees = 0;
        }

    }

    public void turn(double speed) {
        servoMotor.turn(-speed);
    }

    public boolean startFlywheel(){
        flywheelMotor.setRPM(FLYWHEEL_RPM);
        currentRPM = flywheelMotor.getRPM();
        return (Math.abs((currentRPM-FLYWHEEL_RPM) / FLYWHEEL_RPM) <= FLYWHEEL_TOLERENCE);
    }

    public boolean stopFlywheel(){
        flywheelMotor.setRPM(0);
        return (flywheelMotor.getRPM() == 0);
    }
    
    public double getFlywheelRPM(){
        return flywheelMotor.getRPM();
    }
    
    public void stop(){
        
        flywheelMotor.coast();
    }
}
