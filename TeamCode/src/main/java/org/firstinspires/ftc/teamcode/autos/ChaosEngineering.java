package org.firstinspires.ftc.teamcode.autos;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.systems.MaxTurret;
import org.firstinspires.ftc.teamcode.systems.PeregrineConfiguration;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.purple.Point;
import org.firstinspires.ftc.teamcode.purple.Route;

@Autonomous(name = "(!) CE Dual")
public class ChaosEngineering extends OpMode {

    Follower follower;
    int pathState;

    public static final PoseFactory p = PoseFactory.degrees();
    public static final Pose startPose = p.of(30, 133, 270);

    public static final Pose shootoControllo = p.of(40, 118, 0);

    public static final Pose leftShoot = p.of(57, 125, 270);
    public static final Pose el_parko = p.of(8, 120, 0);
    ElapsedTime timer;

    Point beepboop;

    MaxTurret turret = new MaxTurret();


    public static Route startToShoot, shootToPark;

    public Point tar;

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
        turret.init(hardwareMap);
        tar = new Point(56, 71);
    }

    @Override
    public void init_loop() {
        follower.update();
        PeregrineConfiguration.launcher.update(Math.hypot(follower.pose().x() - tar.getX(), follower.pose().y() - tar.getY()), follower.pose());
    }

    @Override
    public void start() {
        startToShoot = new Route(startPose, shootoControllo, leftShoot);
        shootToPark = new Route(leftShoot, el_parko);
        pathState = 1;
    }

    @Override
    public void loop() {
        follower.update();
        PeregrineConfiguration.launcher.update(
                Math.hypot(follower.pose().x() - tar.getX(), follower.pose().y() - tar.getY()),
                follower.pose()
        );


        beepboop = new Point(follower.pose().x(), follower.pose().y(), follower.pose().heading());

        double targetHeading = Math.toDegrees(Math.atan2(71 - beepboop.getY(), 56 - beepboop.getX()));
        turret.update(beepboop, targetHeading);

        switch (pathState) {
            case 1:
                if (!follower.isBusy()) {
                    follower.follow(startToShoot.getPath());
                    pathState = 2;
                }
                break;
            case 2:
                if (!follower.isBusy()) {
                    timer.reset();
                    pathState = 3;
                }
                break;
            case 3:
                if (!follower.isBusy()) {
                    if (timer.seconds() >= 5) {
                        pathState = 4;
                    }
                }
                break;
            case 4:
                if (!follower.isBusy()) {
                    timer.reset();
                    pathState = 5;
                }
            case 5:
                if (!follower.isBusy()) {
                    PeregrineConfiguration.launcher.isLaunching = true;
                    if (timer.seconds() >= 4.0) {
                        PeregrineConfiguration.launcher.isLaunching = false;
                        pathState = 6;
                    }
                }
                break;
            case 6:
                if (!follower.isBusy()) {
                    follower.follow(shootToPark.getPath());
                    pathState = -1;
                }
                break;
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
}
