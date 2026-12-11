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
    final double SERVO_SCALE = -0.103;  // empirically derived
    double servoCenter = 0.5;

    public TurretDriver(HardwareMap hm, String servoName, String flywheelMotorName) {
        this.flywheelMotor = new MotorSpeedController(hm, flywheelMotorName, 6000);
        this.servoMotor = new ServoMotorController(hm, servoName);
        this.flywheelMotor.setDirection(-1);
    }
    
    public void resetTurretPos(){
        servoMotor.goHome();
    }

    public double calc(Pose2D currentPos, Pose2D target){
       // find angle from robot center to target in field coordinate system
        double deltaX = target.getX(DistanceUnit.MM) - currentPos.getX(DistanceUnit.MM);
        double deltaY = target.getY(DistanceUnit.MM) - currentPos.getY(DistanceUnit.MM);
        double aimAngle = Math.atan2(deltaY,deltaX);
        
        // adjust that angle by current robot heading
        double desiredPos = aimAngle - currentPos.getHeading(AngleUnit.RADIANS);
        double servoValue = SERVO_SCALE * desiredPos + servoCenter;
        
        return desiredPos * 57.3;
    }
    
    private double covertToLimit(double initalPos){
        return ((initalPos/(2*Math.PI)) + 0.5)*(70.0/205.0); // maybe divide, also may be 205/70
    }

    public boolean aim(Pose2D currentPos, Pose2D target){
        // find angle from robot center to target in field coordinate system
        double deltaX = target.getX(DistanceUnit.MM) - currentPos.getX(DistanceUnit.MM);
        double deltaY = target.getY(DistanceUnit.MM) - currentPos.getY(DistanceUnit.MM);
        double aimAngle = Math.atan2(deltaY,deltaX);
        
        // adjust that angle by current robot heading
        double desiredPos = aimAngle - currentPos.getHeading(AngleUnit.RADIANS);
        double servoValue = SERVO_SCALE * desiredPos + servoCenter;
        
        servoMotor.setPosition(servoValue);
        
        boolean aimed = Math.abs(servoMotor.getPosition() - desiredPos) < AIM_TOLERANCE;
        return aimed;
    }
    
    public void servoTrim(double val){
        servoCenter += val;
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
