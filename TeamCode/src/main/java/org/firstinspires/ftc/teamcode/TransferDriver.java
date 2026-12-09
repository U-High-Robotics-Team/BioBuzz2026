package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.HardwareMap;

public class TransferDriver {
    
    private MotorSpeedController transferMotor;
    private ServoMotorController blocker;
    private double CLOSED = 0.6;
    private double OPEN = 0.56;

    // initilizes both the treansfer and feed motors in the MotorSpeedController class
    public TransferDriver(HardwareMap hm, String transferMotorName, String feedMotorName){
        this.transferMotor = new MotorSpeedController(hm, transferMotorName, 312);
        this.blocker = new ServoMotorController(hm, feedMotorName);
        this.transferMotor.setDirection(-1);
    }

    // spins motors in directions so they get intaked and held in the transfer system, but not put in the turret
    public void run(){
        this.transferMotor.setRPM(150);
        this.blocker.setPosition(CLOSED);
    }

    // sets motors in transfer to remove balls from system
    public void reverse(){
        this.transferMotor.setRPM(-150);
        this.blocker.setPosition(CLOSED);
    }
    
    // makes all motors in transfer system to turn off
    public void stop(){
        this.transferMotor.setRPM(0);
        this.blocker.setPosition(CLOSED);
    }

    // makes the fly wheel change direction its spinning to load a ball from transfer into the turret
    public void loadTurret(){
        this.transferMotor.setRPM(312);
        this.blocker.setPosition(OPEN);;
    }

    // returns number of balls in transfer system
    //TODO finish method using camera vision (likely Husky lenses)
    public int getNumberOfBalls(){
        return -1;
    }

    // tells driver if balls are in tranfser system
    public boolean ballReady(){
        if(getNumberOfBalls() >= 1){
            return true;
        }else {
            return false;
        }
    }

}