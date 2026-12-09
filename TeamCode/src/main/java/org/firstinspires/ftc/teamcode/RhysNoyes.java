package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.dfrobot.HuskyLens;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp (name = "HuskyLens Tester")
public class RhysNoyes extends OpMode {
    HuskyLens.Block[] blocks;
    HuskyLens FlockCamera;

    @Override
    public void init() {
        FlockCamera = (HuskyLens) hardwareMap.get(HuskyLens.class, "FlockCamera");
    }

    public void loop() {
        blocks = FlockCamera.blocks();

        for (HuskyLens.Block goon : blocks) {
            telemetry.addData("Block", goon.id);
        }
        telemetry.update();
    }
}
