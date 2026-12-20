package org.firstinspires.ftc.teamcode.autos;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import static com.pedropathing.api.Paths.curve;
import static com.pedropathing.api.Paths.line;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.purple.Route;
import org.firstinspires.ftc.teamcode.systems.MaxTurret;
import org.firstinspires.ftc.teamcode.systems.PeregrineConfiguration;

@Autonomous(name="Park Autonomous")
public class ParkAuto extends OpMode {

    Follower follower;
    boolean hasRun = false;

    MaxTurret turret = new MaxTurret();

    Pose startPose = new Pose(30, 134, -90);
    Pose parkPose = new Pose(5, 90, -90);
    @Override
    public void init() {
        follower = Constants.create(hardwareMap);
        follower.setPose(startPose);
        PeregrineConfiguration.endPose = parkPose;
        turret.init(hardwareMap);
    }

    @Override
    public void loop() {
        follower.update();
        if (!hasRun) {
            follower.follow(getParkPath());
            hasRun = true;
        }

    }

    @Override
    public void stop() {
        PeregrineConfiguration.endPose = follower.pose();
        PeregrineConfiguration.turretTransferError = turret.turret.getCurrentPosition();
        follower.stop();
        PeregrineConfiguration.launcher.isLaunching = false;
        PeregrineConfiguration.launcher.isIntaking = false;
        PeregrineConfiguration.launcher.isIntakingBackwards = false;
        PeregrineConfiguration.launcher.isMatchLoaderActive = false;
        PeregrineConfiguration.launcher.isGateOpen = false;
    }

    public Path getParkPath() {
        return new Route(startPose, parkPose).getPath();
    }
}
