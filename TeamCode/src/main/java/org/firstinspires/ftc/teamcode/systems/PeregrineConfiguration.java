package org.firstinspires.ftc.teamcode.systems;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.PeregrineLauncher;
import org.firstinspires.ftc.teamcode.autos.PeregrinePaths;

@TeleOp(name="(!) | INIT")
public class PeregrineConfiguration extends OpMode {
    public static MaxTurret turret = new MaxTurret();
    public static PeregrineLauncher launcher = new PeregrineLauncher();

    public static double turretTransferError = 0.0;
    public static boolean isBlueTeam = false;
    public static Pose endPose = PeregrinePaths.startPose;

    @Override
    public void init() {
        turret.init(hardwareMap);
        launcher.init(hardwareMap);

        endPose = PeregrinePaths.startPose;
        turretTransferError = 0.0;

    }

    @Override
    public void init_loop() {
        if (gamepad1.aWasPressed() || gamepad2.aWasPressed()) {
            isBlueTeam = !isBlueTeam;
        }
        telemetry.addData("Blue Team: ", isBlueTeam);
        telemetry.update();
    }

    @Override
    public void loop() {
        telemetry.addLine("Done!");
        telemetry.update();
    }
}
