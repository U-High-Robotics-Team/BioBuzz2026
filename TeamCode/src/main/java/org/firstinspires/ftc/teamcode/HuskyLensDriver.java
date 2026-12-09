
package org.firstinspires.ftc.teamcode.OfficalCode;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.hardware.dfrobot.HuskyLens;


public class HuskyLensDriver {

    private HuskyLens huskyLens;

    public static final int FRAME_WIDTH = 320;
    public static final int FRAME_HEIGHT = 240;
    public static final int MIN_POLLEN_AREA = 625;
    public static final int CENTER_X = FRAME_WIDTH / 2;
    public static final int CENTER_Y = FRAME_HEIGHT / 2;
    public static final int X_CENTER_TOLERENCE = 12;
    public static final int Y_CENTER_TOLERENCE = 16;

    
    

    public HuskyLensDriver(HardwareMap hm, String cameraName) {
        huskyLens = hm.get(HuskyLens.class, cameraName);
    }

    public void startRecognition() {
        huskyLens.selectAlgorithm(HuskyLens.Algorithm.COLOR_RECOGNITION);
    }


    public HuskyLens getHuskyLens() {
        return huskyLens;
    }

    public void setAlgorithm(HuskyLens.Algorithm algorithm) {
        huskyLens.selectAlgorithm(algorithm);
    }

    public void update() {
        huskyLens.blocks();
    }

    public HuskyLens.Block getLargestBlock() {
        HuskyLens.Block[] blocks = huskyLens.blocks();
        HuskyLens.Block largestBlock = null;
        int maxArea = 0;

        for (HuskyLens.Block block : blocks) {
            int area = block.width * block.height;

            if (area > maxArea) {
                maxArea = area;
                largestBlock = block;
            }
        }

        return largestBlock;
    }
    
    public boolean isValidPollen(HuskyLens.Block block){
        if(block == null) return false;
        if(block.height == 0) return false;
        
        int area = block.width * block.height;
        if (area < MIN_POLLEN_AREA) return false;
        return true;
    }
    public int getID(HuskyLens.Block block){
        return block.id;
    }
    public int getX(HuskyLens.Block block){
        return block.x;
    }
    public int getY(HuskyLens.Block block){
        return block.y;
    }
    public int getWidth(HuskyLens.Block block){
        return block.width;
    }
    public int getHeight(HuskyLens.Block block){
        return block.height;
    }
    
    public int getHorizontalOffset(HuskyLens.Block block){
        return block.x - CENTER_X;
    }
    public int getVerticalOffset(HuskyLens.Block block){
        return block.y - CENTER_Y;
    }
    public boolean isCentered (HuskyLens.Block block){
        
    return Math.abs(getHorizontalOffset(block)) <= X_CENTER_TOLERENCE
            && Math.abs(getVerticalOffset(block)) <= Y_CENTER_TOLERENCE;

        
    }
    
    

}
