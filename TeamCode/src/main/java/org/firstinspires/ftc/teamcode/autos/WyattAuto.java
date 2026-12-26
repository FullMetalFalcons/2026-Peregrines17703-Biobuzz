package org.firstinspires.ftc.teamcode.autos;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.purple.*;
import org.firstinspires.ftc.teamcode.systems.MaxTurret;
import org.firstinspires.ftc.teamcode.systems.PeregrineConfiguration;

@Autonomous(name="(*) wma") // UNTESTED AUTO
public class WyattAuto  extends OpMode {
   Follower follower;
   int pathstate = 1;

    Pose StartPose = new Pose(38.5, 8, Math.toRadians(90));
    Pose Shoot = new Pose(57, 8, Math.toRadians(90));
    Pose Flower = new Pose(8.4, 46.9, Math.toRadians(180));
    Pose Park = new Pose(10.4, 93.1, Math.toRadians(180));
    Pose cp_ControlFlowerPark = new Pose(53.31, 93.3, Math.toRadians(0));
    ElapsedTime timer;

    Point beepboop;

    MaxTurret turret = new MaxTurret();



    Route StartToShoot, ShootToFlower, FlowerToPark;

    public Point tar;

    @Override
    public void init(){
        follower = Constants.create(hardwareMap);
        PeregrineConfiguration.launcher.isLaunching = false;
        PeregrineConfiguration.launcher.isIntaking = false;
        PeregrineConfiguration.launcher.isIntakingBackwards = false;
        PeregrineConfiguration.launcher.isMatchLoaderActive = false;
        PeregrineConfiguration.launcher.isGateOpen = false;
        follower.setPose(StartPose);
        timer = new ElapsedTime();
        turret.init(hardwareMap);
        tar = new Point(56, 71);

    }
    @Override
    public void start(){
        StartToShoot = new Route(StartPose, Shoot);
        ShootToFlower = new Route(Shoot, Flower);
        FlowerToPark = new Route(Flower, cp_ControlFlowerPark, Park);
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
        switch (pathstate) {
            case 1:
                if (!follower.isBusy()) {
                    follower.follow(StartToShoot.getPath());
                    pathstate = 2;
                }
                break;
            case 2:
                if (!follower.isBusy()) {
                    timer.reset();
                    pathstate = 3;
                }
                break;
            case 3:
                if (!follower.isBusy()) {
                    PeregrineConfiguration.launcher.isLaunching = true;
                    if (timer.seconds() >= 4.0) {
                        PeregrineConfiguration.launcher.isLaunching = false;
                        pathstate = 4;
                    }
                }
                break;
            case 4:
                if (!follower.isBusy()) {
                    PeregrineConfiguration.launcher.isMatchLoaderActive = true;
                    follower.follow(ShootToFlower.getPath());
                    pathstate = 5;
                }
                break;
            case 5:
                if (!follower.isBusy()) {
                    timer.reset();
                    pathstate = 6;
                }
                break;
            case 6:
                if (!follower.isBusy()) {
                    PeregrineConfiguration.launcher.isIntaking = true;
                    if (timer.seconds() >= 4.0) {
                        PeregrineConfiguration.launcher.isIntaking = false;
                        pathstate = 7;
                    }
                }
                break;
            case 7:
                if (!follower.isBusy()) {
                    follower.follow(FlowerToPark.getPath());
                    pathstate = 8;
                }
                break;
            case 8:
                if (!follower.isBusy()) {
                    PeregrineConfiguration.launcher.isMatchLoaderActive = false;
                    pathstate = -1;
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
