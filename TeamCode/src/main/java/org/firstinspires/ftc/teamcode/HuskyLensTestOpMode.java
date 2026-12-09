package org.firstinspires.ftc.teamcode.OfficalCode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.hardware.dfrobot.HuskyLens;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp(name = "HuskyLens Obelisk Telemetry", group = "HuskyLens")
public class HuskyLensTestOpMode extends LinearOpMode {

    private HuskyLensDriver huskyLensDriver;

    @Override
    public void runOpMode() {
        huskyLensDriver = new HuskyLensDriver(hardwareMap, "huskylens");
        huskyLensDriver.setAlgorithm(HuskyLens.Algorithm.COLOR_RECOGNITION);

        telemetry.addData("Status", "HuskyLens Initialized. Waiting for Start.");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            telemetry.addData("Connected", huskyLensDriver.getHuskyLens().knock());

            HuskyLens.Block closestBlock = huskyLensDriver.getLargestBlock();
                
            if (closestBlock != null) {
                telemetry.addData("Closest Color ID", huskyLensDriver.getID(closestBlock));
                telemetry.addData("Center (X, Y)", "(%d, %d)", huskyLensDriver.getX(closestBlock), huskyLensDriver.getY(closestBlock));
                telemetry.addData("Size (W x H)", "%d x %d", huskyLensDriver.getWidth(closestBlock), huskyLensDriver.getHeight(closestBlock));
                telemetry.addData ("Is valid pollen?", huskyLensDriver.isValidPollen(closestBlock));
                telemetry.addData("Is centered?", huskyLensDriver.isCentered(closestBlock));
            } else {
                telemetry.addData("Status", "No learned colors detected");
            }

            telemetry.update();
        }
    }
}
