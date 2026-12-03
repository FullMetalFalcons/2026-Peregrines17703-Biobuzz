package org.firstinspires.ftc.teamcode.tuning;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;

import com.qualcomm.hardware.dfrobot.HuskyLens;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.HardwareMap;

// throw some ahh Rhys Noyes
@TeleOp (name = "HuskyLens Tester")
public class RhysNoyes extends OpMode {
    HuskyLens.Block[] blocks;
    HuskyLens FlockCamera;

    public void init(HardwareMap hwMap) {
        FlockCamera = hwMap.get(HuskyLens.class, "FlockCamera");
    }

    @Override
    public void init() {

    }

    public void loop() {
        blocks = FlockCamera.blocks();

        for (HuskyLens.Block goon : blocks) {
            telemetry.addData("Block", goon.id);
        }
        telemetry.update();
    }
}
