package org.firstinspires.ftc.teamcode;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.purple.Point;
import org.firstinspires.ftc.teamcode.purple.Route;

@Autonomous(name="(*) Kestrel Dual-Auto")
public class KestrelAuto extends OpMode {

    Follower follower;
    ElapsedTime timer;
    double targetHeading, cycleTime;
    Point tar, robotPoint;
    int pathState;
    MaxTurret turret;
    public static final PoseFactory p = PoseFactory.degrees();
    public static final Pose startPose = p.of(54, 8, 90);
    public static final Pose waitPose = p.of(61, 71, 90);
    public static final Pose parkPose = p.of(10, 121, 0);
    public static final Pose CP_waitToPark = p.of(62, 140, 0);

    public static Route startToWait, waitToPark;


    @Override
    public void init() {
        follower = Constants.create(hardwareMap);

        PeregrineConfiguration.launcher.isLaunching = false;
        PeregrineConfiguration.launcher.isIntaking = false;
        PeregrineConfiguration.launcher.isIntakingBackwards = false;
        PeregrineConfiguration.launcher.isMatchLoaderActive = false;
        PeregrineConfiguration.launcher.isGateOpen = false;

        follower.setPose(startPose);
        timer = new ElapsedTime();
        turret = new MaxTurret();
        turret.init(hardwareMap);

        robotPoint = new Point(follower.pose().x(), follower.pose().y(), follower.pose().heading());
        cycleTime = 2.5;
    }

    @Override
    public void start() {
        timer.reset();
        startToWait = new Route(startPose, waitPose);
        waitToPark = new Route(waitPose, CP_waitToPark, parkPose);

        tar = new Point(56, 71);
        pathState = 1;
    }
    @Override
    public void loop() {
        robotPoint.update(follower.pose().x(), follower.pose().y(), follower.pose().heading());

        targetHeading = Math.toDegrees(Math.atan2(tar.getY() - robotPoint.getY(), tar.getX() - robotPoint.getX()));

        turret.update(robotPoint, targetHeading);
        follower.update();
        PeregrineConfiguration.launcher.update(
                Math.hypot(follower.pose().x() - tar.getX(), follower.pose().y() - tar.getY()),
                follower.pose()
        );

        switch (pathState) {
            case 1:
                if (!follower.isBusy()) {
                    PeregrineConfiguration.launcher.isLaunching = true;
                    if (timer.seconds() >= cycleTime) {
                        PeregrineConfiguration.launcher.isLaunching = false;
                        PeregrineConfiguration.launcher.isIntaking = false;
                        pathState = 2;
                    }
                }
                break;
            case 2:
                if (!follower.isBusy()) {
                    follower.follow(startToWait.getPath());
                    pathState = 3;
                }
                break;
            case 3:
                if (!follower.isBusy()) {
                    timer.reset();
                    pathState = 4;
                }
                break;
            case 4:
                if (!follower.isBusy()) {
                    if (timer.seconds() >= 10) {
                        follower.follow(waitToPark.getPath());
                        pathState = 5;
                    }
                }
            case 5:
                if (!follower.isBusy()) {
                    PeregrineConfiguration.launcher.isLaunching = false;
                    PeregrineConfiguration.launcher.isIntaking = false;
                    PeregrineConfiguration.launcher.isIntakingBackwards = false;
                    PeregrineConfiguration.launcher.isMatchLoaderActive = false;
                    pathState = -1;
                }
                break;
        }

        PeregrineConfiguration.endPose = follower.pose();
    }

    @Override
    public void stop() {
        PeregrineConfiguration.endPose = follower.pose();
        follower.stop();
        PeregrineConfiguration.launcher.isLaunching = false;
        PeregrineConfiguration.launcher.isIntaking = false;
        PeregrineConfiguration.launcher.isIntakingBackwards = false;
        PeregrineConfiguration.launcher.isMatchLoaderActive = false;
        PeregrineConfiguration.launcher.isGateOpen = false;
    }
}
