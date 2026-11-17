package org.firstinspires.ftc.teamcode;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.curves.Curve;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import static com.pedropathing.api.Paths.curve;
import static com.pedropathing.api.Paths.line;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.gamepad1;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.purple.Route;

@Autonomous(name="Park Autonomous")
public class ParkAuto extends OpMode {

    Follower follower;
    boolean hasRun = false;

    Pose startPose = new Pose(30, 134, -90);
    Pose parkPose = new Pose(5, 123, -90);
    @Override
    public void init() {
        follower = Constants.create(hardwareMap);
        follower.setPose(startPose);
        PeregrineAutonomous.lastPose = parkPose;
    }
    @Override
    public void init_loop() {
        if (gamepad1.aWasPressed()) {
            PeregrineAutonomous.isBlueTeam = !PeregrineAutonomous.isBlueTeam;
        }
        telemetry.addData("team blue", PeregrineAutonomous.isBlueTeam);
        telemetry.update();
    }

    @Override
    public void loop() {
        follower.update();
        if (!hasRun) {
            follower.follow(getParkPath());
            hasRun = true;
        }

    }

    public Path getParkPath() {
        return new Route(startPose, parkPose).getPath();
    }
}
