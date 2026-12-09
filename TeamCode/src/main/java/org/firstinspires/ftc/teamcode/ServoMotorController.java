package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class ServoMotorController {
    
    // techicaly not its speed, it just is the added position that the servo attempts to reach
    private final double MAX_SPEED = 0.005;
    private final double TURN_POS_MAX = 1;
    private final double TURN_POS_MIN = 0;
    private Servo servo;

    public ServoMotorController(HardwareMap hm, String servoName) {
        servo = hm.get(Servo.class, servoName);
    }

    public void turn(double speed) {
        if(speed > MAX_SPEED){
            speed = MAX_SPEED;
        }
        if(speed < -MAX_SPEED){
            speed = -MAX_SPEED;
        }
        checkDirection();
        servo.setPosition(servo.getPosition() + speed);
    }

    public void setPosition(double pos){
        this.servo.setPosition(pos);
    }

     public double getPosition(){
        return this.servo.getPosition();
    }
    
    public void goHome(){
        servo.setPosition(0.5);
    }

    private void checkDirection(){
        if(servo.getPosition() >= TURN_POS_MAX){
            servo.setDirection(Servo.Direction.REVERSE);
        }
        if(servo.getPosition() <= TURN_POS_MIN){
            servo.setDirection(Servo.Direction.FORWARD);
        }
    }
}